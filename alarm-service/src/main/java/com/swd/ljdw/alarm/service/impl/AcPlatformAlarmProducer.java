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
 * @Description AC平台报警
 * @Author ZCone
 * @Since 2023/7/31 18:30
 */
@Component
public class AcPlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    private static final String EX_DATA_KEY = LocationEumDef.EXT_AC;
    private static final Integer ALARM_TYPE_ID_AC_ON = AlarmTypeConstant.ALARM_TYPE_AC_ON;
    private static final Integer ALARM_TYPE_ID_AC_OFF = AlarmTypeConstant.ALARM_TYPE_AC_OFF;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportStatus(position)
                && notSupportOldData(position);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String acPre = Optional.ofNullable(prePosition)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .orElse(null);
        String acCur = Optional.ofNullable(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .orElse(null);
        if (Objects.isNull(acPre)
                || Objects.isNull(acCur)
                || Objects.equals(acCur, acPre)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        //AC开启：off==>on
        if (satisfyTheAlarmInterval(ALARM_TYPE_ID_AC_ON, alarmTime, lastAlarmsTime)
                && Objects.equals(acPre, LocationEumDef.EXT_AC_CLOSE)
                && !Objects.equals(acCur, LocationEumDef.EXT_AC_CLOSE)) {
            return getAlarm(ALARM_TYPE_ID_AC_ON);
        }

        //AC关闭：on==>off
        if (satisfyTheAlarmInterval(ALARM_TYPE_ID_AC_OFF, alarmTime, lastAlarmsTime)
                && !Objects.equals(acPre, LocationEumDef.EXT_AC_CLOSE)
                && Objects.equals(acCur, LocationEumDef.EXT_AC_CLOSE)) {
            return getAlarm(ALARM_TYPE_ID_AC_OFF);
        }

        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

}