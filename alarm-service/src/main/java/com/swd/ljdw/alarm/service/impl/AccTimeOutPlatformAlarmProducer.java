package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.config.AccChangeLogImeis;
import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/3/24
 */
@Slf4j
@Component
public class AccTimeOutPlatformAlarmProducer extends AbstractPlatformAlarmProducer{
    private static final String EX_DATA_KEY = LocationEumDef.Ext_Acc_Status;
    private static final Integer MACHINE_ALARM_SWITCH = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING;
    private static final Integer ALARM_TYPE_ID = AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT;

    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private ConsumerConfig consumerConfig;
    @Autowired
    private AccChangeLogImeis accChangeLogImeis;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportOldData(position)
                && alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH, carAlarmSwitchMap)
                && satisfyTheAlarmInterval(ALARM_TYPE_ID, alarmTime, lastAlarmsTime);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Integer threshold = getConfigValue(carAlarmSwitchMap);
        if (Objects.isNull(threshold)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        String latestAccTime = terminalCacheService.getLatestAccTime(position.getImei());
        String[] latestAccTimeArr = Optional.ofNullable(latestAccTime)
                .map(timeAndStatus -> timeAndStatus.split(","))
                .filter(strArr -> strArr.length == 2)
                .orElse(null);
        if (Objects.isNull(latestAccTimeArr)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        String lastTime = latestAccTimeArr[0];
        String preStatus = latestAccTimeArr[1];
        if (Objects.isNull(preStatus) || Integer.parseInt(preStatus) == LocationEumDef.Ext_Acc_Off) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        int diffSeconds = DateTimeUtil.diffSeconds(alarmTime, lastTime);
        Integer accStatus = Optional.of(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY))
                .map(Integer::parseInt)
                .orElse(null);

        boolean triggerAlarm = threshold < diffSeconds && (Objects.isNull(accStatus) || !Objects.equals(accStatus, LocationEumDef.Ext_Acc_Off));

        if (triggerAlarm && accChangeLogImeis.getImeis().contains(position.getImei())) {
            log.info("设备:{},触发疲劳驾驶告警,threshold:{},diffSeconds时长:{}秒,latestAccTime:{},curPos:{}", position.getImei(),threshold,
                    diffSeconds, latestAccTime, JSON.toJSONString(position));
        }


        return triggerAlarm ? getAlarm(ALARM_TYPE_ID, diffSeconds)
                : PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    @Override
    public boolean satisfyTheAlarmInterval(Integer alarmTypeId, String alarmTime, Map<String, String> lastAlarmsTime) {
        String lastTime = lastAlarmsTime.get(Objects.toString(alarmTypeId));
        return StringUtils.isBlank(lastTime)
                || DateTimeUtil.diffSeconds(alarmTime, lastTime) > consumerConfig.getAlarmAccTimeoutIntervalSecond();
    }

    private Integer getConfigValue(Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        return Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(MACHINE_ALARM_SWITCH))
                .map(CarAlarmSwitch::getValue)
                .map(Integer::valueOf)
                .orElse(null);
    }
}
