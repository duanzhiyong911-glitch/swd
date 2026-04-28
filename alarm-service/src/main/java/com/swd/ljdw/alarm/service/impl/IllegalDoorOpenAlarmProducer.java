package com.swd.ljdw.alarm.service.impl;

import com.google.common.base.Splitter;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 非法开门告警
 *
 * @author lrk
 * @date 2025/11/25
 */
@Service
public class IllegalDoorOpenAlarmProducer implements PlatformAlarmProducer {

    @Autowired
    private RedisService redisService;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        // 有门磁状态、告警开才处理
        Map<String, String> exDataMap = position.getExDataMap();
        return (exDataMap.containsKey(PositionEumDef.DOOR_CONTACT_1_STATE) || exDataMap.containsKey(PositionEumDef.DOOR_CONTACT_2_STATE))
                && alarmSwitchShouldBeOpen(AlarmTypeConstant.ILLEGAL_DOOR_OPEN_ALARM, carAlarmSwitchMap);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String nowState = position.getExDataMap().containsKey(PositionEumDef.DOOR_CONTACT_1_STATE)
                ? position.getExDataMap().get(PositionEumDef.DOOR_CONTACT_1_STATE)
                : position.getExDataMap().get(PositionEumDef.DOOR_CONTACT_2_STATE);
        String preState = null;
        if (Objects.nonNull(prePosition)) {
            preState = prePosition.getExDataMap().containsKey(PositionEumDef.DOOR_CONTACT_1_STATE)
                    ? prePosition.getExDataMap().get(PositionEumDef.DOOR_CONTACT_1_STATE)
                    : prePosition.getExDataMap().get(PositionEumDef.DOOR_CONTACT_2_STATE);
        }
        int doorContactNumber = position.getExDataMap().containsKey(PositionEumDef.DOOR_CONTACT_1_STATE) ? 1 : 2;

        String terKey = RedisUtil.getTerHashId(position.getImei());
        String field = RedisConstant.FIELD_ILLEGAL_DOOR_OPEN_ALARM_FLAG + doorContactNumber;
        // 当前状态为关
        if (StringUtils.equals(nowState, "0")) {
            // 上一个状态为开，移除非法开门告警标识
            if (StringUtils.equals(preState, "1")) {
                redisService.del(terKey, field);
            }
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        // 已处于非法开门报警，不再报警
        String alarmFlag = redisService.get(terKey, field);
        if (StringUtils.isNotBlank(alarmFlag)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        // 判断是否在非法开门时间段内
        String nowHourMin = DateFormatUtils.format(DateTimeUtil.StringToDateTime(position.getPointDt()), "HHmm");
        CarAlarmSwitch carAlarmSwitch = carAlarmSwitchMap.get(AlarmTypeConstant.ILLEGAL_DOOR_OPEN_ALARM);
        // ddHHmm;ddHHmm|ddHHmm;ddHHmm|ddHHmm;ddHHmm
        // dd有01和02
        for (String timePeriod : Splitter.on("|").split(carAlarmSwitch.getValue())) {
            String[] split = timePeriod.split(";");
            if (split.length == 2) {
                boolean match = DateTimeUtil.isBetweenTime("ddHHmm", "01" + nowHourMin, split[0], split[1])
                        || DateTimeUtil.isBetweenTime("ddHHmm", "02" + nowHourMin, split[0], split[1]);
                if (match) {
                    redisService.set(terKey, field, "1");
                    return AlarmTypeConstant.ILLEGAL_DOOR_OPEN_ALARM + "," + doorContactNumber;
                }
            }
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
}
