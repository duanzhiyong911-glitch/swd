package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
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
public class LowPowerPlatformAlarmProducer extends AbstractPlatformAlarmProducer{
    private static final String EX_DATA_KEY_POWER_PERCENT = LocationEumDef.Ext_Power_Percent;
    private static final String EX_DATA_KEY_BACK_UP_VOLTAGE = LocationEumDef.Ext_Back_Up_Voltage;

    private static final Integer ALARM_TYPE_ID = AlarmTypeConstant.ALARM_TYPE_POWER_LACK;

    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private ConsumerConfig consumerConfig;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportOldData(position);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Map<String, Integer> powerLackMap;
        if (CollectionUtils.isEmpty(powerLackMap = consumerConfig.getPowerLackMap().get(ter.getMachineTypeId()))) {
            // 低电量
            return parseBackUpPowerLackDefault(prePosition, position, alarmTime, lastAlarmsTime);
        } else {
            // 低电压
            return parseBackUpPowerLack(position, powerLackMap, alarmTime, lastAlarmsTime);
        }
    }

    private String parseBackUpPowerLackDefault(PositionDto prePosition, PositionDto position, String alarmTime, Map<String, String> lastAlarmsTime) {
        if (!satisfyTheAlarmInterval(ALARM_TYPE_ID, alarmTime, lastAlarmsTime)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        Integer curPowerPercent = Optional.ofNullable(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY_POWER_PERCENT))
                .map(Integer::valueOf)
                .orElse(null);
        if (Objects.isNull(curPowerPercent) || curPowerPercent >= consumerConfig.getPowerLackPercent()) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        //当前电量小于20%；前一次电量为空或者>=20%
        Integer prePowerPercent = Optional.ofNullable(prePosition)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY_POWER_PERCENT))
                .map(Integer::valueOf)
                .orElse(null);
        if (Objects.isNull(prePowerPercent) || prePowerPercent >= consumerConfig.getPowerLackPercent()) {
            return getAlarm(ALARM_TYPE_ID);
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    /**
     * 解析低电告警
     * @param position 定位信息
     * @param powerLackMap 低电告警阈值
     */
    private String parseBackUpPowerLack(PositionDto position, Map<String, Integer> powerLackMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Integer volt = Optional.ofNullable(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY_BACK_UP_VOLTAGE))
                .map(Integer::valueOf)
                .orElse(null);
        if (Objects.isNull(volt)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        if (canCheckBackUpPowerLack(position.getImei(), volt, powerLackMap.get(ConsumerConfig.RESET_THRESHOLD))) {
            return checkBackUpPowerLack(position, volt, powerLackMap.get(ConsumerConfig.OCCUR_THRESHOLD), alarmTime, lastAlarmsTime);
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    /**
     * 是否可以进行内电低电告警
     * @param imei imei
     * @param voltage 电压
     * @param resetThreshold 阈值
     * @return 是否可以进行内电低电告警
     */
    private boolean canCheckBackUpPowerLack(String imei, int voltage, int resetThreshold) {
        boolean powerLackOccur = terminalCacheService.isPowerLackOccur(imei);
        if (powerLackOccur && voltage < resetThreshold) {
            return false;
        }
        if (powerLackOccur) {
            terminalCacheService.updatePowerLackOccur(imei, null);
        }
        return true;
    }

    /**
     * 检查内电低电告警
     * @param position 位置信息
     * @param voltage 电压
     * @param occurThreshold 阈值
     */
    private String checkBackUpPowerLack(PositionDto position, int voltage, int occurThreshold, String alarmTime, Map<String, String> lastAlarmsTime) {
        if (voltage <= occurThreshold
                && satisfyTheAlarmInterval(ALARM_TYPE_ID, alarmTime, lastAlarmsTime)) {
            terminalCacheService.updatePowerLackOccur(position.getImei(), Objects.toString(voltage));
            log.info("imei:{}被判定为断电告警，当前电压{}", position.getImei(), voltage);
            return getAlarm(ALARM_TYPE_ID);
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
}
