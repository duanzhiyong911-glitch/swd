package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.DoorEventStat;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.mapper.core.DoorEventStatMapper;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 开门超时告警
 *
 * @author lrk
 * @date 2025/11/25
 */
@Service
public class DoorOpenTimeoutAlarmProducer implements PlatformAlarmProducer {

    @Autowired
    private DoorEventStatMapper doorEventStatMapper;

    @Autowired
    private RedisService redisService;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap,
                                 String alarmTime, Map<String, String> lastAlarmsTime) {
        // 有门磁状态、告警开才处理
        Map<String, String> exDataMap = position.getExDataMap();
        return (exDataMap.containsKey(PositionEumDef.DOOR_CONTACT_1_STATE) || exDataMap.containsKey(PositionEumDef.DOOR_CONTACT_2_STATE))
                && alarmSwitchShouldBeOpen(AlarmTypeConstant.DOOR_OPEN_TIMEOUT_ALARM, carAlarmSwitchMap)
                && Objects.nonNull(prePosition);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap,
                            String alarmTime, Map<String, String> lastAlarmsTime) {
        String nowState = position.getExDataMap().containsKey(PositionEumDef.DOOR_CONTACT_1_STATE)
                ? position.getExDataMap().get(PositionEumDef.DOOR_CONTACT_1_STATE)
                : position.getExDataMap().get(PositionEumDef.DOOR_CONTACT_2_STATE);
        String preState = prePosition.getExDataMap().containsKey(PositionEumDef.DOOR_CONTACT_1_STATE)
                ? prePosition.getExDataMap().get(PositionEumDef.DOOR_CONTACT_1_STATE)
                : prePosition.getExDataMap().get(PositionEumDef.DOOR_CONTACT_2_STATE);
        int doorContactNumber = position.getExDataMap().containsKey(PositionEumDef.DOOR_CONTACT_1_STATE) ? 1 : 2;
        String terKey = RedisUtil.getTerHashId(position.getImei());
        String field = RedisConstant.FIELD_DOOR_OPEN_TIMEOUT_ALARM_FLAG + doorContactNumber;


        // 【关...关】和【关...开】不用判断是否超时
        if (StringUtils.equals(preState, "0")) {
            redisService.del(terKey, field);
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        // 已处于开门超时报警，不再报警
        String alarmFlag = redisService.get(terKey, field);
        if (StringUtils.isNotBlank(alarmFlag)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        // 【开...关】和【开...开】需要判断是否超时
        if (StringUtils.equals(preState, "1")) {
            CarAlarmSwitch carAlarmSwitch = carAlarmSwitchMap.get(AlarmTypeConstant.DOOR_OPEN_TIMEOUT_ALARM);
            int openTimeoutThreshold = Integer.parseInt(carAlarmSwitch.getValue());
            DoorEventStat doorEventStat = doorEventStatMapper.selectLastRecord(carAlarmSwitch.getCarId(), doorContactNumber);
            if (Objects.nonNull(doorEventStat)) {
                long diffSeconds = DateTimeUtil.diffSeconds(position.getPointDt(), DateTimeUtil.dateTimeToString(doorEventStat.getDoorOpenTime()));
                if (diffSeconds >= (openTimeoutThreshold * 60L)) {
                    redisService.set(terKey, field, "1");
                    return AlarmTypeConstant.DOOR_OPEN_TIMEOUT_ALARM + "," + doorContactNumber;
                }
            }
        }

        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
}
