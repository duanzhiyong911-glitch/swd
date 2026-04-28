package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/3/27
 */
@Slf4j
@Component
public class BatteryBreakPlatformAlarmProducer extends AbstractPlatformAlarmProducer{
    private static final String EX_DATA_KEY = LocationEumDef.Ext_Voltage;
    private static final Integer MACHINE_ALARM_SWITCH = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_BATTERY_BREAK;
    private static final Integer ALARM_TYPE_ID = AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK;

    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private ConsumerConfig consumerConfig;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String value = Optional.of(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .orElse(null);
        return notSupportOldData(position)
                && Objects.nonNull(value)
                && alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH, carAlarmSwitchMap);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Map<String, Integer> batteryBreakMap;
        if (CollectionUtils.isEmpty(batteryBreakMap = consumerConfig.getBatteryBreakMap().get(ter.getMachineTypeId()))) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        @SuppressWarnings("OptionalGetWithoutIsPresent")
        int volt = Optional.of(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .map(Integer::parseInt)
                .get();
        if (canCheckBatteryBreak(position.getImei(), volt, batteryBreakMap.get(ConsumerConfig.RESET_THRESHOLD))) {
            return checkBatteryBreak(position, volt, batteryBreakMap.get(ConsumerConfig.OCCUR_THRESHOLD), alarmTime, lastAlarmsTime);
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    /**
     * 是否可以进行断电告警
     * @param imei imei
     * @param voltage 电压
     * @param resetThreshold 阈值
     * @return 是否可以进行断电告警
     */
    private boolean canCheckBatteryBreak(String imei, int voltage, int resetThreshold) {
        boolean batteryBreakOccur = terminalCacheService.isBatteryBreakOccur(imei);
        if (batteryBreakOccur && voltage < resetThreshold) {
            return false;
        }
        if (batteryBreakOccur) {
            terminalCacheService.updateBatteryBreakOccur(imei, null);
        }
        return true;
    }

    /**
     * 检查断电告警
     * @param position 位置信息
     * @param voltage 电压
     * @param occurThreshold 阈值
     */
    private String checkBatteryBreak(PositionDto position, int voltage, int occurThreshold, String alarmTime, Map<String, String> lastAlarmsTime) {
        if (voltage <= occurThreshold
                && satisfyTheAlarmInterval(ALARM_TYPE_ID, alarmTime, lastAlarmsTime)) {
            terminalCacheService.updateBatteryBreakOccur(position.getImei(), Objects.toString(voltage));
            log.info("imei:{}被判定为断电告警，当前电压{}", position.getImei(), voltage);
            return getAlarm(ALARM_TYPE_ID);
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
}
