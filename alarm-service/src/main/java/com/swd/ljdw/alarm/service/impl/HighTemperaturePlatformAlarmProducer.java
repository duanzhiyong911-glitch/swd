package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/3/24
 */
@Component
public class HighTemperaturePlatformAlarmProducer extends AbstractPlatformAlarmProducer{
    private static final String EX_DATA_KEY = LocationEumDef.Ext_Temperature;
    private static final Integer MACHINE_ALARM_SWITCH = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_HIGH_TEMPERATURE;
    private static final Integer ALARM_TYPE_ID = AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH;

    @Autowired
    private ConsumerConfig consumerConfig;
    
    @Autowired
    private LowTemperaturePlatformAlarmProducer lowTemperaturePlatformAlarmProducer;
    

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String value = Optional.of(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .orElse(null);
        //状态数据复用前一次定位，不做温度报警
        return notSupportStatus(position)
                && Objects.nonNull(value)
                && alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH, carAlarmSwitchMap);
                // && satisfyTheAlarmInterval(ALARM_TYPE_ID, alarmTime, lastAlarmsTime);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        BigDecimal threshold = getConfigValue(carAlarmSwitchMap);
        BigDecimal temperature = Optional.of(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .map(BigDecimal::new)
                .get();
        return lowTemperaturePlatformAlarmProducer.verifyAlarm(temperature, threshold, position, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH)
                ? getAlarm(ALARM_TYPE_ID, threshold)
                : PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    private BigDecimal getConfigValue(Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        return Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(MACHINE_ALARM_SWITCH))
                .map(CarAlarmSwitch::getValue)
                .map(BigDecimal::new)
                .filter(val -> BigDecimal.valueOf(consumerConfig.getTemperatureHighLimit()).compareTo(val) >= 0)
                .orElse(null);
    }

    private boolean triggerAlarm(BigDecimal temperature, BigDecimal threshold) {
        return Objects.nonNull(threshold)
                && temperature.compareTo(threshold) >= 0;
    }
}

