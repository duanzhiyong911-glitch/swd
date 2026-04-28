package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.util.NumberUtils;
import com.swd.ljdw.alarm.util.PositionUtil;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.apache.commons.lang3.StringUtils;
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
public class OverSpeedPlatformAlarmProducer extends AbstractPlatformAlarmProducer{

    private static final Integer MACHINE_ALARM_SWITCH = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED;
    private static final Integer ALARM_TYPE_ID = AlarmTypeConstant.ALARM_TYPE_OVER_SPEED;

    private static final String OVERSPEED_SWITCH_ON = "1";

    @Autowired
    private ConsumerConfig consumerConfig;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        boolean alarmSwitchOpen = alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH, carAlarmSwitchMap);
        boolean speedNotNull = Objects.nonNull(position.getSpeed());

        // 当警报开关开启且速度不为null时,判断是否满足产生超速详单记录条件
        if (alarmSwitchOpen && speedNotNull) {
            speedDetailRecordMark(position, carAlarmSwitchMap);
        }

        //状态数据复用前一次定位，不做超速报警
        return notSupportStatus(position)
                && speedNotNull
                && alarmSwitchOpen
                && satisfyTheAlarmInterval(ALARM_TYPE_ID, alarmTime, lastAlarmsTime);
    }

    private void speedDetailRecordMark(PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        BigDecimal threshold = getConfigValue(carAlarmSwitchMap);
        boolean triggerAlarm = triggerAlarm(position.getSpeed(), threshold);
        if (triggerAlarm){
            Map<String, String> stringStringMap = PositionUtil.exDataString2Map(position.getExData());
            stringStringMap.put(PositionEumDef.EXT_OVERSPEED_SWITCH, OVERSPEED_SWITCH_ON);
            stringStringMap.put(PositionEumDef.EXT_OVERSPEED_SWITCH_THRESHOLD, String.valueOf(threshold));
            position.setExData(PositionUtil.exDataMap2String(stringStringMap));
        }
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        BigDecimal threshold = getConfigValue(carAlarmSwitchMap);
        return triggerAlarm(position.getSpeed(), threshold)
                ? getAlarm(ALARM_TYPE_ID, threshold.intValue())
                : PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    private BigDecimal getConfigValue(Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        String value = Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(MACHINE_ALARM_SWITCH))
                .map(CarAlarmSwitch::getValue)
                .orElse(null);
        boolean formatValid = StringUtils.isNotBlank(value)
                            && NumberUtils.isDouble(value);
        if (!formatValid) {
            return null;
        }
        BigDecimal configValue  = new BigDecimal(value);
        BigDecimal overSpeedLowLimit = BigDecimal.valueOf(consumerConfig.getOverSpeedLowLimit());
        BigDecimal overSpeedHighLimit = BigDecimal.valueOf(consumerConfig.getOverSpeedHighLimit());
        return  overSpeedLowLimit.compareTo(configValue) < 0
                && overSpeedHighLimit.compareTo(configValue) >= 0
                ? configValue : null;
    }

    private boolean triggerAlarm(Integer speed, BigDecimal threshold) {
        return Objects.nonNull(threshold)
                && BigDecimal.valueOf(speed).compareTo(threshold) > 0;
    }
}
