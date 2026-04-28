package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.MachineAlarmSwitch;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 低压报警处理器
 */
@Component
public class LowVoltagePlatformAlarmProducer extends AbstractPlatformAlarmProducer{
    private static final String EX_DATA_KEY = PositionEumDef.Ext_Voltage;
    private static final Integer MACHINE_ALARM_SWITCH = MachineAlarmSwitch.ALARM_SWITCH_LOW_VOLTAGE;
    private static final Integer ALARM_TYPE_ID = AlarmTypeConstant.ALARM_TYPE_UNDERVOLTAGE;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportStatus(position) && StrUtil.isNotBlank(getExDataValue(position, EX_DATA_KEY)) && alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH, carAlarmSwitchMap);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Double switchValue = getConfigValue(carAlarmSwitchMap);
        String exDataValue = getExDataValue(position, EX_DATA_KEY);
        if (StrUtil.isBlank(exDataValue)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        double value = Double.parseDouble(exDataValue);
        return Objects.nonNull(switchValue) && value < switchValue * 1000 ? getAlarm(ALARM_TYPE_ID, (int) value) : PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    // 低压开关阈值
    private Double getConfigValue(Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        return Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(MACHINE_ALARM_SWITCH))
                .map(CarAlarmSwitch::getValue)
                .filter(NumberUtil::isNumber)
                .map(Double::parseDouble)
                .orElse(null);
    }
}
