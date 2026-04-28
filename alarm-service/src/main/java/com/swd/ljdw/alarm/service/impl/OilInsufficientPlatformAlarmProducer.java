package com.swd.ljdw.alarm.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.MachineAlarmSwitch;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

/**
 * @Description OilInsufficientPlatformAlarmProducer
 * @Author wangyi
 * @Date 2024-10-25
 */
@Service
@Slf4j
public class OilInsufficientPlatformAlarmProducer extends AbstractPlatformAlarmProducer {
    
    @Autowired
    private RedisService redisService;
    
    @Autowired
    private ConsumerConfig consumerConfig;
    
    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportOldData(position)
                && alarmSwitchShouldBeOpen(MachineAlarmSwitch.INSUFFICIENT_FUEL_ALERT, carAlarmSwitchMap);
    }
    
    /**
     * 处理方法，无需处理或没有生成告警返回null
     *
     * @param prePosition       上次定位
     * @param position          当前定位
     * @param carAlarmSwitchMap 设备告警开关
     * @param alarmTime         告警时间
     * @param lastAlarmsTime    上次告警时间集合
     * @return 告警
     */
    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        BigDecimal curOil = getOil(position);
        if (curOil == null) {
            log.info("IMEI={},当前油量为 null ,不进入底油报警判断,prePosition={},position={}", position.getImei(),
                    JSONObject.toJSONString(prePosition),
                    JSONObject.toJSONString(position));
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        String value = carAlarmSwitchMap.get(MachineAlarmSwitch.INSUFFICIENT_FUEL_ALERT).getValue();
        String redisKey = RedisConstant.INSUFFICIENT_OIL_KEY + position.getImei();
        log.info("IMEI={},开始进行低油告警判定,当前油量{}L, 报警阈值{}L", position.getImei(), curOil, value);
        
        // 当前油量大于告警值，则删除低油记录
        if (value.isEmpty() || curOil.compareTo(new BigDecimal(value)) > 0) {
            redisService.del(redisKey);
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        
        Map<String, String> lowOilTag = redisService.getAll(redisKey);
        // 当前油量小于告警值，则生成告警开始标记
        if (lowOilTag == null || lowOilTag.get(RedisConstant.INSUFFICIENT_OIL_START_TIME) == null) {
            // 第一次进入低油，需要生成告警开始标记
            log.info("IMEI={}, 第一次进入低油区间", position.getImei());
            redisService.set(redisKey, RedisConstant.INSUFFICIENT_OIL_START_TIME, alarmTime);
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }
        
        // 判断是否可以触发报警
        String startTime = lowOilTag.get(RedisConstant.INSUFFICIENT_OIL_START_TIME);
        if (DateTimeUtil.diffSeconds(alarmTime, startTime) >= consumerConfig.getAlarmLowOilIntervalSecond()
                && lowOilTag.get(RedisConstant.INSUFFICIENT_OIL_ALARM_TAG) == null) {
            // 如果已经过了告警间隔时间，且之前未报过警，则生成告警标记
            log.info("IMEI={}, 低油告警已触发", position.getImei());
            redisService.set(redisKey, RedisConstant.INSUFFICIENT_OIL_ALARM_TAG, alarmTime);
            return getAlarm(AlarmTypeConstant.INSUFFICIENT_FUEL_ALERT, curOil.intValue());
        }
        
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
    
    private BigDecimal getOil(PositionDto pos) {
        // 1. 检查输入参数
        if (pos == null || pos.getExDataMap() == null) {
            return null;
        }

        BigDecimal main = Optional.ofNullable(pos)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(PositionEumDef.Ext_Oil_Volum))
                .map(BigDecimal::new)
                .orElse(null);
        BigDecimal auxiliary = Optional.ofNullable(pos)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(PositionEumDef.Ext_Oil_Volum1))
                .map(BigDecimal::new)
                .orElse(null);

        if (main == null && auxiliary == null) {
            return null;
        }

        // 4. 计算总和（处理单个为null的情况）
        return Optional.ofNullable(main).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(auxiliary).orElse(BigDecimal.ZERO));
    }
}
