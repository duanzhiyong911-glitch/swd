package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.PathPlanAlarmSwitch;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.MapUtils;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * @author LSY
 * @since 2023/3/27
 */
@Slf4j
@Component
public class RoutePlanPlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    private static final Integer MACHINE_ALARM_SWITCH_OUTSIDE_THE_PATH = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OUTSIDE_THE_PATH;
    private static final Integer ALARM_TYPE_ID_OUTSIDE_THE_PATH = AlarmTypeConstant.ALARM_TYPE_OUTSIDE_THE_PATH;

    private static final Integer MACHINE_ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED;
    private static final Integer ALARM_TYPE_ID_WITHIN_THE_PATH_AND_OVER_SPEED = AlarmTypeConstant.ALARM_TYPE_WITHIN_THE_PATH_AND_OVER_SPEED;

    @Autowired
    private TerminalCacheService terminalCacheService;

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Long carId = terminalCacheService.getCarIdByImei(position.getImei());
        List<PathPlanAlarmSwitch> pathPlanAlarmSwitchList = terminalCacheService.getPathPlanAlarmSwitchByCarId(carId);

        StringJoiner stringJoiner = new StringJoiner(":");
        for (PathPlanAlarmSwitch pathPlanAlarmSwitch : pathPlanAlarmSwitchList) {
            String routePlanAlarm = parseRoutePlanAlarm(carId, position, pathPlanAlarmSwitch, carAlarmSwitchMap, alarmTime, lastAlarmsTime);
            if (StringUtils.isNotBlank(routePlanAlarm)) {
                stringJoiner.add(routePlanAlarm);
            }
        }
        String alarms = stringJoiner.toString();
        return StringUtils.isBlank(alarms) ? PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE : alarms;
    }

    /**
     * 路径规划告警判断
     * @param carId carId
     * @param position 定位信息
     * @param pathPlanAlarmSwitch 路径规划配置
     */
    private String parseRoutePlanAlarm(Long carId, PositionDto position, PathPlanAlarmSwitch pathPlanAlarmSwitch, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        if (!isEffectivePlan(position, pathPlanAlarmSwitch, alarmTime)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        if (withinThePath(position, pathPlanAlarmSwitch)) {
            return parseRoutePlanOverSpeedAlarm(position, pathPlanAlarmSwitch, carAlarmSwitchMap, alarmTime, lastAlarmsTime);
        } else if (alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH_OUTSIDE_THE_PATH, carAlarmSwitchMap)
                && satisfyTheRoutePlanAlarmInterval(position, pathPlanAlarmSwitch, alarmTime)){
            terminalCacheService.updatePathPlanAlarmLastTime(carId, pathPlanAlarmSwitch.getId(), alarmTime);
            return getAlarm(ALARM_TYPE_ID_OUTSIDE_THE_PATH, pathPlanAlarmSwitch.getId());
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    /**
     * 是否是生效的路径规划
     * @param position 定位信息
     * @param pathPlanAlarmSwitch 路径规划
     * @return 是否是生效的路径规划
     */
    private boolean isEffectivePlan(PositionDto position, PathPlanAlarmSwitch pathPlanAlarmSwitch, String alarmTime) {
        Integer mainSwitch = pathPlanAlarmSwitch.getMainSwitch();

        String triggerStartTime = pathPlanAlarmSwitch.getTriggerStartTime();
        int startSeconds = DateTimeUtil.hmsStrToSeconds(triggerStartTime);

        String triggerEndTime = pathPlanAlarmSwitch.getTriggerEndTime();
        int endSeconds = DateTimeUtil.hmsStrToSeconds(triggerEndTime);

        String utcTime = alarmTime.split(" ")[1];
        int seconds = DateTimeUtil.hmsStrToSeconds(utcTime);

        boolean isEffectivePlan = (mainSwitch == 1 && DateTimeUtil.withinTheTimeFrame(seconds, startSeconds, endSeconds));
        if (!isEffectivePlan) {
            log.info("路径规划设置不生效，当前时间为{}，路径规划设置开关{}，开始时间（UTC）{}，结束时间（UTC）{}，原始数据{}", utcTime, pathPlanAlarmSwitch.getMainSwitch(), pathPlanAlarmSwitch.getTriggerStartTime(), pathPlanAlarmSwitch.getTriggerEndTime(), position);
        }
        return isEffectivePlan;
    }

    /**
     * 是否在路径内
     * @param position 定位信息
     * @param pathPlanAlarmSwitch 路径信息
     * @return 是否在路径内
     */
    private boolean withinThePath(PositionDto position, PathPlanAlarmSwitch pathPlanAlarmSwitch) {
        // 单位：米
        Double offsetDistance = pathPlanAlarmSwitch.getOffsetDistance();
        List<Point> pointList = pathPlanAlarmSwitch.getPointList();

        if (pointList.isEmpty()) {
            throw new IllegalArgumentException("路径缺失点位");
        }

        // 只有一个点位
        if (pointList.size() == 1) {
            Point point = pointList.get(0);
            double distance = MapUtils.getDistance(position.getLon(), position.getLat(), point.getX(), point.getY());
            return Double.compare(offsetDistance, distance) >= 0;
        }

        // 多于一个点位
        Point pointA,pointB;
        for (int index = 1; index < pointList.size(); index++) {
            pointA = pointList.get(index - 1);
            pointB = pointList.get(index);

            double distance = MapUtils.pointToSegDist(position.getLon(), position.getLat(), pointA.getX(), pointA.getY(), pointB.getX(), pointB.getY());
            if (Double.compare(offsetDistance, distance) >= 0) {
                log.info("找到满足范围的局部路径，局部路径经纬度点A{},{}，点B{},{}，原始数据{}", pointA.getX(), pointA.getY(), pointB.getX(), pointB.getY(), position);
                return true;
            }
        }
        return false;
    }

    /**
     * 路径规划超速告警
     * @param position 定位信息
     * @param pathPlanAlarmSwitch 路径信息
     */
    private String parseRoutePlanOverSpeedAlarm(PositionDto position, PathPlanAlarmSwitch pathPlanAlarmSwitch, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        boolean withinThePathAndOverSpeed = alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED, carAlarmSwitchMap);
        if (!withinThePathAndOverSpeed) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        //状态数据复用前一次定位，不做超速计算
        if(position.getTerStatusFlag()) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        if (pathPlanAlarmSwitch.getOverSpeedOpen() == 0) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        if (!satisfyTheAlarmInterval(ALARM_TYPE_ID_WITHIN_THE_PATH_AND_OVER_SPEED, alarmTime, lastAlarmsTime)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        Double overSpeedThreshold = pathPlanAlarmSwitch.getOverSpeedThreshold();
        return BigDecimal.valueOf(position.getSpeed()).compareTo(BigDecimal.valueOf(overSpeedThreshold)) > 0
                ? getAlarm(ALARM_TYPE_ID_WITHIN_THE_PATH_AND_OVER_SPEED, pathPlanAlarmSwitch.getId())
                : PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    /**
     * 是否满足告警时间间隔
     * @param position 定位信息
     * @param pathPlanAlarmSwitch 路径规划信息
     * @return 是否满足告警时间间隔
     */
    private boolean satisfyTheRoutePlanAlarmInterval(PositionDto position, PathPlanAlarmSwitch pathPlanAlarmSwitch, String alarmTime) {
        Integer alarmTimeInterval = pathPlanAlarmSwitch.getAlarmTimeInterval();
        if (Objects.isNull(alarmTimeInterval)) {
            throw new IllegalArgumentException("路径规划告警间隔缺失, 原始数据 " + JSON.toJSONString(position));
        }

        String lastTime = pathPlanAlarmSwitch.getLastAlarmTime();
        if (StringUtils.isNotBlank(lastTime) && alarmTimeInterval < 0) {
            log.info("路径规划设置只报警一次，上次报警UTC时间为{}，原始数据{}", lastTime, position);
            return false;
        }
        boolean meetTheRoutePlanAlarmInterval = StringUtils.isBlank(lastTime) || DateTimeUtil.diffSeconds(alarmTime, lastTime) > alarmTimeInterval;
        if (!meetTheRoutePlanAlarmInterval) {
            log.info("路径规划设置告警间隔不满足，上次报警UTC时间为{}，路径规划设置间隔{}s，原始数据{}", lastTime, alarmTimeInterval, position);
        }
        return meetTheRoutePlanAlarmInterval;
    }
}
