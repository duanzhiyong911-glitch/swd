package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.dto.req.CarPowerStatisticsDto;
import com.swd.ljdw.alarm.entity.dto.res.CarPowerStatisticsVo;
import com.swd.ljdw.alarm.entity.po.CarPowerStatistics;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description 车辆充电统计
 * @Author ZCone
 * @Since 2023/5/24 9:52
 */
public interface CarPowerStatisticsService {

    /**
     * 车辆充电统计
     * @param carPowerStatistics 车辆充电统计
     */
    void insert(CarPowerStatistics carPowerStatistics);

    /**
     * 更新
     * @param carPowerStatistics 车辆电量统计
     */
    void update(CarPowerStatistics carPowerStatistics);

    /**
     * 获取最新一条充电统计记录
     * @param imei imei号
     * @return CarPowerStatistics
     */
    CarPowerStatistics getByImeiLimit(String imei);

    JsonResult<List<CarPowerStatisticsVo>> getChargingSta(TokenUser user, CarPowerStatisticsDto carPowerStatisticsDto);

    void getChargingStaExport(CarPowerStatisticsDto carPowerStatisticsDto, HttpServletResponse response, TokenUser user);

    List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType);

}



