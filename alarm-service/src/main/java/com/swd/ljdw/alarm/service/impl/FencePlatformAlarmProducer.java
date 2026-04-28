package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.constant.TerControlCmd;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.mq.TerControlDto;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.util.GeoFenceUtil;
import com.swd.ljdw.alarm.util.PositionUtil;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * @author LSY
 * @since 2023/3/27
 */
@Slf4j
public abstract class FencePlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    private static final Integer ALARM_TYPE_FENCE_IN = AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN;
    private static final Integer ALARM_TYPE_FENCE_OUT = AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT;

    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private DeviceService deviceService;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportOldData(position)
                && notSupportStatus(position)
                && Objects.nonNull(prePosition)
                && !isSamePoint(prePosition, position);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        List<CarFence> carFenceList = getFenceList(position.getImei());
        return fenceAlarm(prePosition, position, carFenceList);
    }

    private boolean isSamePoint(PositionDto prePosition, PositionDto position) {
        return Objects.equals(prePosition.getLon(), position.getLon())
                && Objects.equals(prePosition.getLat(), position.getLat());
    }

    /**
     * 获取围栏列表
     * @param imei imei
     * @return 围栏列表
     */
    protected abstract List<CarFence> getFenceList(String imei);

    private String fenceAlarm(PositionDto prePosition, PositionDto position, List<CarFence> carFenceList) {
        if (CollectionUtils.isEmpty(carFenceList)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        StringJoiner stringJoiner = new StringJoiner(":");
        for (CarFence carFence : carFenceList) {
            if (!isInSwitch(carFence) && !isOutSwitch(carFence)) {
                log.warn("设备:{},围栏[{}]未开启", position.getImei(),carFence);
                continue;
            }

            if (CarFenceConstant.Polygon.equals(carFence.getType()) || CarFenceConstant.Circle.equals(carFence.getType())) {
                List<Point> points = GeoFenceUtil.getPoints(carFence.getPoints());
                String alarm = handleFenceAlarm(prePosition, position, carFence, points, carFence.getType());
                if (StringUtils.isNotBlank(alarm)) {
                    stringJoiner.add(alarm);
                }
            } else if (CarFenceConstant.District.equals(carFence.getType())) {
                //行政围栏由多个多边形围栏构成，存储的数据用“_”分割
                String[] pointArray = carFence.getPoints().split("_");
                for (String s : pointArray) {
                    List<Point> points = GeoFenceUtil.getPoints(s);
                    String alarm = handleFenceAlarm(prePosition, position, carFence, points, CarFenceConstant.Polygon);
                    if (StringUtils.isNotBlank(alarm)) {
                        stringJoiner.add(alarm);
                    }
                }
            } else {
                log.warn("设备:{},未知围栏类型[{}]", position.getImei(), carFence);
            }
        }
        String alarms = stringJoiner.toString();
        return StringUtils.isBlank(alarms) ? PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE : alarms;
    }

    private static boolean isOutSwitch(CarFence carFence) {
        return Objects.isNull(carFence.getOutSwitch()) || carFence.getOutSwitch();
    }

    private static boolean isInSwitch(CarFence carFence) {
        return Objects.isNull(carFence.getInSwitch()) || carFence.getInSwitch();
    }

    private String handleFenceAlarm(PositionDto prePosition, PositionDto position, CarFence carFence, List<Point> points, Integer fenceShape) {
        boolean inFencePre = false;
        boolean inFenceCurrent = false;
        if (CarFenceConstant.Polygon.equals(fenceShape)) {
            inFencePre = PositionUtil.isInPolygon(prePosition.getLon(), prePosition.getLat(), points);
            inFenceCurrent = PositionUtil.isInPolygon(position.getLon(), position.getLat(), points);
        } else if (CarFenceConstant.Circle.equals(fenceShape)) {
            inFencePre = PositionUtil.isInCircle(prePosition.getLon(), prePosition.getLat(), points, carFence.getRadius());
            inFenceCurrent = PositionUtil.isInCircle(position.getLon(), position.getLat(), points, carFence.getRadius());
        }

        int fkIdType;
        if (Objects.equals(carFence.getObjectType(), ObjectTypeEnum.ORGANIZATION.getType())) {
            fkIdType = FkIdType.ENT;
        } else if (Objects.equals(carFence.getObjectType(), ObjectTypeEnum.DEPARTMENT.getType())) {
            fkIdType = FkIdType.DEPT;
        } else {
            fkIdType = FkIdType.EMPLOYEE;
        }
        Long fkId = carFence.getObjectId();

        //入围栏
        if (isInSwitch(carFence) && !inFencePre && inFenceCurrent) {
            Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
            //S101A特殊处理：入围栏报警通知终端
            if (Objects.equals(ter.getMachineTypeId(), MachineTypeID.S101A)) {
                fenceAlarmNoticeToTerminal(ter.getImei(), TerControlCmd.OilCmd.S101A.getSupplyOilCmd());
            }
            //入围栏断油电
            if (Objects.equals(carFence.getIsSupportControlPoil(), 2)) {
                deviceService.sendOilCmd(fkIdType, fkId, ter);
            }
            log.info("设备:{},进入围栏[{}]", position.getImei(),carFence);
            return getAlarm(ALARM_TYPE_FENCE_IN, carFence.getCarFenceId());
        }
        //出围栏
        if (isOutSwitch(carFence) && inFencePre && !inFenceCurrent) {
            Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
            //S101A特殊处理：出围栏报警通知终端
            if (Objects.equals(ter.getMachineTypeId(), MachineTypeID.S101A)) {
                fenceAlarmNoticeToTerminal(ter.getImei(), TerControlCmd.OilCmd.S101A.getStopOilCmd());
            }
            //出围栏断油电
            if (Objects.equals(carFence.getIsSupportControlPoil(), 1)) {
                deviceService.sendOilCmd(fkIdType, fkId, ter);
            }
            log.info("设备:{},离开围栏[{}]", position.getImei(),carFence);
            return getAlarm(ALARM_TYPE_FENCE_OUT, carFence.getCarFenceId());
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    /**
     * S101A特殊处理：围栏报警通知终端
     * @param imei imei号
     * @param oilCmd 油电指令
     */
    private void fenceAlarmNoticeToTerminal(String imei, String oilCmd) {
        TerControlDto terControl = new TerControlDto();
        terControl.setImei(imei);
        terControl.setControlName(oilCmd);
        terControl.setWebCmd(false);
        String topic = terminalCacheService.getCmdQueueByImei(imei);
        mqProducer.sendCmdToGatewayProtocol(topic, terControl);
    }
}
