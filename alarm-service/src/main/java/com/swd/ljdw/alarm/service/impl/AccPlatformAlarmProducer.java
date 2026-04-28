package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/3/27
 */
@Service
public class AccPlatformAlarmProducer extends AbstractPlatformAlarmProducer {
    private static final String EX_DATA_KEY = LocationEumDef.Ext_Acc_Status;
    private static final Integer MACHINE_ALARM_SWITCH_ACC_ON = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN;
    private static final Integer ALARM_TYPE_ID_ACC_ON = AlarmTypeConstant.ALARM_TYPE_ACC_OPEN;
    private static final Integer MACHINE_ALARM_SWITCH_ACC_OFF = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE;
    private static final Integer ALARM_TYPE_ID_ACC_OFF = AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportOldData(position);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Integer accPre = Optional.ofNullable(prePosition)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .map(Integer::valueOf)
                .orElse(null);
        Integer accCur = Optional.ofNullable(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .map(Integer::valueOf)
                .orElse(null);
        if (Objects.isNull(accPre)
                || Objects.isNull(accCur)
                || Objects.equals(accCur, accPre)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        //ACC打火：off==>on
        if (alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH_ACC_ON, carAlarmSwitchMap)
                && satisfyTheAlarmInterval(ALARM_TYPE_ID_ACC_ON, alarmTime, lastAlarmsTime)
                && Objects.equals(accPre, LocationEumDef.Ext_Acc_Off)
                && !Objects.equals(accCur, LocationEumDef.Ext_Acc_Off)) {
            return getAlarm(ALARM_TYPE_ID_ACC_ON);
        }

        //ACC熄火：on==>off
        if (alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH_ACC_OFF, carAlarmSwitchMap)
                && satisfyTheAlarmInterval(ALARM_TYPE_ID_ACC_OFF, alarmTime, lastAlarmsTime)
                && !Objects.equals(accPre, LocationEumDef.Ext_Acc_Off)
                && Objects.equals(accCur, LocationEumDef.Ext_Acc_Off)) {
            return getAlarm(ALARM_TYPE_ID_ACC_OFF);
        }

        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
}
