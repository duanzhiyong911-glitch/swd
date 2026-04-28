package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @Description 车门平台报警
 * @Author ZCone
 * @Since 2023/7/31 18:31
 */
@Component
public class DoorPlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    private static final String EX_DATA_KEY = LocationEumDef.EXT_DOOR;
    private static final Integer ALARM_TYPE_ID_DOOR_ON = AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN;
    private static final Integer ALARM_TYPE_ID_DOOR_CLOSE = AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportStatus(position)
                && notSupportOldData(position);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String doorPre = Optional.ofNullable(prePosition)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .orElse(null);
        String doorCur = Optional.ofNullable(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .orElse(null);
        if (Objects.isNull(doorPre)
                || Objects.isNull(doorCur)
                || Objects.equals(doorCur, doorPre)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        //车门开启：off==>on
        if (satisfyTheAlarmInterval(ALARM_TYPE_ID_DOOR_ON, alarmTime, lastAlarmsTime)
                && Objects.equals(doorPre, LocationEumDef.EXT_DOOR_CLOSE)
                && !Objects.equals(doorCur, LocationEumDef.EXT_DOOR_CLOSE)) {
            return getAlarm(ALARM_TYPE_ID_DOOR_ON);
        }

        //车门关闭：on==>off
        if (satisfyTheAlarmInterval(ALARM_TYPE_ID_DOOR_CLOSE, alarmTime, lastAlarmsTime)
                && !Objects.equals(doorPre, LocationEumDef.EXT_DOOR_CLOSE)
                && Objects.equals(doorCur, LocationEumDef.EXT_DOOR_CLOSE)) {
            return getAlarm(ALARM_TYPE_ID_DOOR_CLOSE);
        }

        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

}