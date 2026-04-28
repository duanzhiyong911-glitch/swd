package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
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
 * @Description 充电结束
 * @Author ZCone
 * @Since 2023/5/24 14:55
 */
@Slf4j
@Component
public class ChargingEnd implements Charging {

    @Autowired
    private PositionRedisService positionRedisService;
    @Autowired
    private CarPowerStatisticsService carPowerStatisticsService;

    @Override
    public void chargingHandle(PositionDto position) {
        String cacheChargingStatus = positionRedisService.getPosChargingStatus(position);
        if (StringUtils.isBlank(cacheChargingStatus)) {
            return;
        }
        //四种非充电中的状态则不需要再结束充电
        if (Objects.equals(cacheChargingStatus, LocationEumDef.EXT_CHARGING_STATUS_INVALID)
            || Objects.equals(cacheChargingStatus, LocationEumDef.EXT_CHARGING_STATUS_INIT)
            || Objects.equals(cacheChargingStatus, LocationEumDef.EXT_CHARGING_STATUS_NOT_CHARGING)
            || Objects.equals(cacheChargingStatus, LocationEumDef.EXT_CHARGING_STATUS_CHARGE_COMPLETE)) {
            return;
        }
        String imei = position.getImei();
        String chargingStatus = position.getExDataMap().get(LocationEumDef.EXT_CHARGING_STATUS);
        String vehiclePowerPercent = position.getExDataMap().get(LocationEumDef.EXT_VEHICLE_POWER_PERCENT);
        Date utcDate = DateTimeUtil.getUTCDate();
        CarPowerStatistics dbCarPowerStatistics = carPowerStatisticsService.getByImeiLimit(imei);
        if (Objects.nonNull(dbCarPowerStatistics)) {
            // 更新
            dbCarPowerStatistics.setChargingStatus(Integer.parseInt(chargingStatus));
            dbCarPowerStatistics.setEndPowerPercent(StringUtils.isNotBlank(vehiclePowerPercent) ? Integer.parseInt(vehiclePowerPercent) : 0);
            dbCarPowerStatistics.setChargingEndTime(utcDate);
            dbCarPowerStatistics.setLon(Objects.nonNull(position.getLon()) ? position.getLon() : 0D);
            dbCarPowerStatistics.setLat(Objects.nonNull(position.getLat()) ? position.getLat() : 0D);
            dbCarPowerStatistics.setUpdateTime(utcDate);
            dbCarPowerStatistics.setAccumulatePowerPercent(Math.max(dbCarPowerStatistics.getEndPowerPercent() - dbCarPowerStatistics.getStartPowerPercent(), 0));
            dbCarPowerStatistics.setAccumulateChargingTime(DateUtil.between(dbCarPowerStatistics.getChargingStartTime(), dbCarPowerStatistics.getChargingEndTime(), DateUnit.MINUTE));
            carPowerStatisticsService.update(dbCarPowerStatistics);
            // 更新缓存
            positionRedisService.modifyPosChargingStatus(position, chargingStatus);
            log.info("设备结束充电，更新充电状态并入库，imei={}，chargingStatus={}", position.getImei(), chargingStatus);
        }
    }

}
