package com.swd.ljdw.alarm.service.impl;


import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.GeneralConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 超载平台报警
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoadPlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    private static final Integer ALARM_TYPE_OVER_LOAD = AlarmTypeConstant.ALARM_TYPE_OVER_LOAD;
    private static final String EX_DATA_KEY_LOAD = PositionEumDef.HEAVY_DUTY_VALUE;
    private static final String OVER_LOAD_COUNT_KEY = "overLoadCount";
    private static final int REQUIRED_CONSECUTIVE_POINTS = 5;

    private final RedisService redisService;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return notSupportStatus(position)
                && notSupportOldData(position)
                && alarmSwitchShouldBeOpen(ALARM_TYPE_OVER_LOAD, carAlarmSwitchMap)
                && ifBluetoothNeedHeavyData(position);
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String imei = position.getImei();
        String terHashId = RedisUtil.getTerHashId(imei);

        // 获取载重阈值
        BigDecimal threshold = getConfigValue(carAlarmSwitchMap);
        if (Objects.isNull(threshold)) {
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        // 获取当前载重和速度
        BigDecimal load = Optional.of(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(EX_DATA_KEY_LOAD))
                .map(BigDecimal::new)
                .orElse(null);

        Integer speed = Optional.of(position)
                .map(PositionDto::getSpeed)
                .orElse(null);

        // 判断是否为超载报警点
        boolean isOverLoadPoint = Objects.nonNull(load) && Objects.nonNull(speed)
                && speed > 0 && load.compareTo(threshold) >= 0;

        if (isOverLoadPoint) {
            String countStr = redisService.get(terHashId, OVER_LOAD_COUNT_KEY);
            if (StringUtil.isNotBlank(countStr) && Integer.parseInt(countStr) >= REQUIRED_CONSECUTIVE_POINTS) {
                log.info("设备imei:{}，该连续超重报警区间 已触发过 报警！！", imei);
                return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
            }
            // 使用hincrBy增加计数
            Long count = redisService.hincrBy(terHashId, OVER_LOAD_COUNT_KEY, 1);
            if (count == REQUIRED_CONSECUTIVE_POINTS) {
                // 达到连续5个点，产生报警
                return getAlarm(ALARM_TYPE_OVER_LOAD, load);
            }
        } else {
            if (Objects.nonNull(load) && Objects.nonNull(speed)) {
                // 不是超载报警点，重置计数
                redisService.del(terHashId, OVER_LOAD_COUNT_KEY);
            }
        }
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    private BigDecimal getConfigValue(Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        return Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(ALARM_TYPE_OVER_LOAD))
                .map(CarAlarmSwitch::getValue)
                .map(BigDecimal::new)
                .orElse(null);
    }

    /**
     * 如果是蓝牙包，需要判断是否有载重数据
     */
    private boolean ifBluetoothNeedHeavyData(PositionDto position) {
        if (StringUtils.isBlank(position.getExDataMap().get(PositionEumDef.EXT_BLUETOOTH_MAC))) {
            return true;
        }
        return StringUtils.isNotBlank(position.getExDataMap().get(GeneralConstant.HEAVY_DUTY_VALUE));
    }
}
