package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.po.Car;

/**
 * 设备统计
 * @Description
 * @Author Jaffer
 */
public interface CarStatisticsService {

    void updateFleetCarStatusById(String imei, String dataDt);

    void saveFleetCarStatusById(Car car, String location, String dataDt);


}
