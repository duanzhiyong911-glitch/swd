package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.dto.mileage.MileageDto;
import com.swd.ljdw.location.entity.dto.mileage.MileageDayStaFullInfoDto;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.vo.TotalFuelConsumption;

import java.util.List;
import java.util.Map;

public interface OilVolumeService {

    /**
     * 获取设备总油耗
     *
     * @param imei
     * @param startTime
     * @param endTime
     * @param mapType
     * @return
     */
    TotalFuelConsumption getTotalFuelConsumption(String imei, String startTime, String endTime, Integer mapType);


    /**
     * 获取每日油耗
     *
     * @param carId
     * @param startTime
     * @param endTime
     * @param timeZoneSecond
     * @return
     */
    Map<String, Double> getDailyFuelConsumption(Long carId, String startTime, String endTime, Integer timeZoneSecond);


    /**
     * 获取每日油耗(非油量归档算法)
     * @param positions
     * @param mileageDto
     * @return
     */
    Map<String, Double> getOldVersionDailyFuelConsumption(List<Position> positions, MileageDto mileageDto, List<MileageDayStaFullInfoDto> mileageDayStaFullInfos);
}
