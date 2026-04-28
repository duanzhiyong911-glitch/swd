package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.CarPowerStatistics;
import com.swd.ljdw.alarm.service.CarPowerStatisticsService;
import com.swd.ljdw.alarm.service.Charging;
import com.swd.ljdw.alarm.service.PositionRedisService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
 * @Description 充电开始
 * @Author ZCone
 * @Since 2023/5/24 14:54
 */
@Slf4j
@Component
public class ChargingStart implements Charging {

    @Autowired
    private PositionRedisService positionRedisService;
    @Autowired
    private CarPowerStatisticsService carPowerStatisticsService;

    @Override
    public void chargingHandle(PositionDto position) {
        String cacheChargingStatus = positionRedisService.getPosChargingStatus(position);
        if (StringUtils.isNotBlank(cacheChargingStatus)) {
            //两种充电中的状态则不需要再开始充电
            if (Objects.equals(cacheChargingStatus, LocationEumDef.EXT_CHARGING_STATUS_AC_CHARGING)
                    || Objects.equals(cacheChargingStatus, LocationEumDef.EXT_CHARGING_STATUS_DC_CHARGING)) {
                return;
            }
        }
        String chargingStatus = position.getExDataMap().get(LocationEumDef.EXT_CHARGING_STATUS);
        String vehiclePowerPercent = position.getExDataMap().get(LocationEumDef.EXT_VEHICLE_POWER_PERCENT);
        Date utcDate = DateTimeUtil.getUTCDate();
        // 入库
        CarPowerStatistics carPowerStatistics = new CarPowerStatistics();
        carPowerStatistics.setId(IdUtil.getSnowflakeNextId());
        carPowerStatistics.setImei(position.getImei());
        carPowerStatistics.setChargingStatus(Integer.parseInt(chargingStatus));
        carPowerStatistics.setStartPowerPercent(StringUtils.isNotBlank(vehiclePowerPercent) ? Integer.parseInt(vehiclePowerPercent) : 0);
        carPowerStatistics.setChargingStartTime(utcDate);
        carPowerStatistics.setCreateTime(utcDate);
        carPowerStatistics.setUpdateTime(utcDate);
        carPowerStatisticsService.insert(carPowerStatistics);
        //更新缓存
        positionRedisService.modifyPosChargingStatus(position, chargingStatus);
        log.info("设备开始充电，更新充电状态并入库，imei={}，chargingStatus={}", position.getImei(), chargingStatus);
    }

}
