package com.swd.ljdw.general.feign;

import com.swd.ljdw.general.entity.pojo.CarPowerStatisticsVo;

import java.util.List;

/**
 * @author zcone
 */
public interface CarPowerStatisticsService {

    /**
     * 单个设备充电统计
     * @param carId 设备id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param mapType 地图类型
     * @return CarPowerStatisticsVo
     */
    List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType);

}
