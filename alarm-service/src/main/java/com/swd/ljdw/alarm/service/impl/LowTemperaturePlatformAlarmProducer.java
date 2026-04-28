package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.service.TemperatureHumidityAlarmService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/3/24
 */
@Component
@Slf4j
public class LowTemperaturePlatformAlarmProducer extends AbstractPlatformAlarmProducer{
    private static final String EX_DATA_KEY = LocationEumDef.Ext_Temperature;
    private static final Integer MACHINE_ALARM_SWITCH = CarAlarmSwitchConstant.CAR_ALARM_SWITCH_LOW_TEMPERATURE;
    private static final Integer ALARM_TYPE_ID = AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW;

    @Autowired
    private ConsumerConfig consumerConfig;
    
    @Autowired
    private RedisService redisService;
    
    @Autowired
    private TemperatureHumidityAlarmService temperatureHumidityAlarmService;
    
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
        return verifyAlarm(temperature, threshold, position, AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW)
                ? getAlarm(ALARM_TYPE_ID, threshold)
                : PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
    
    public boolean verifyAlarm(BigDecimal temperature, BigDecimal threshold, PositionDto position, Integer alarmTypeId) {
        String imei = position.getImei();
        String redisKey = RedisConstant.TEMP_ALARM_HEAD + imei + "#" + alarmTypeId;
        String pointDt = position.getPointDt();
        String status = alarmTypeId.equals(AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH) ? "高" : "低";
        
        // 判断是否超温
        boolean isEffectiveExceed = triggerAlarm(temperature, threshold, alarmTypeId);
        log.info("imei = {}, 当前主设备{}超{}温", imei, isEffectiveExceed ? "已" : "未", status);
        
        // 获取redis中的超温标记
        Map<String, String> labelAlarmMarkers = redisService.getAll(redisKey);
        
        // 记录是否在超温中
        boolean isOvering = CollUtil.isNotEmpty(labelAlarmMarkers);
        if (!isOvering) {
            if (!isEffectiveExceed) {
                // 未在报警中，且未满足超温，直接返回
                return false;
            }
            log.info("imei = {}, 当前设备第一次进入超{}温状态, 温度为{}℃, 储存超温标记, 产生报警", imei, status, temperature);
            // 满足报警条件，则添加入记录
            Long id = temperatureHumidityAlarmService.saveStartAlarm(imei, position, alarmTypeId);
            redisService.set(redisKey, RedisConstant.TEMP_ID_FLAG, id.toString());
            return true;
        }
        
        // 正在超温中
        if (!isEffectiveExceed) {
            // 获取报警id标记
            String redisId = labelAlarmMarkers.get(RedisConstant.TEMP_ID_FLAG);
            // 如果已经恢复温度，则保存入库，清除报警缓存
            redisService.del(redisKey);
            // 达到报警要求则保存入库，未达到要求，则清除报警记录
            if (redisId == null) {
                log.error("id为空，无法保存结束点入库");
                return false;
            }
            temperatureHumidityAlarmService.saveEndAlarm(Long.parseLong(redisId), pointDt);
            log.info("imei = {}, 当前设备已恢复正常温度，保存结束点入库", imei);
        }
        return false;
    }
    
    private BigDecimal getConfigValue(Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        String value = Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(MACHINE_ALARM_SWITCH))
                .map(CarAlarmSwitch::getValue)
                .orElse(null);
        if (StringUtils.isBlank(value)) {
            return null;
        }
        BigDecimal configValue  = new BigDecimal(value);
        return BigDecimal.valueOf(consumerConfig.getTemperatureLowLimit()).divide(new BigDecimal(100), RoundingMode.UP).compareTo(configValue) <= 0
                ? configValue : null;
    }
    
    private boolean triggerAlarm(BigDecimal temperature, BigDecimal threshold, Integer alarmTypeId) {
        if (threshold == null) {
            log.info("温度报警阈值为空，不进行报警");
            return false;
        }
        return alarmTypeId.equals(AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH)
                ? temperature.compareTo(threshold) >= 0
                : alarmTypeId.equals(AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW) && temperature.compareTo(threshold) <= 0;
    }
}
