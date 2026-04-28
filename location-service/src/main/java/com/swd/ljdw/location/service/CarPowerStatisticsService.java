package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsDto;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsVo;

import java.util.List;

/**
 * 使用alarm模块的
 * @Description 车辆充电统计
 * @Author ZCone
 * @Since 2023/5/25 17:42
 */
@Deprecated
public interface CarPowerStatisticsService {

    /**
     * 获取列表
     * @param carPowerStatisticsDto 充电统计dto
     * @return CarPowerStatisticsVo
     */
    List<CarPowerStatisticsVo> getList(List<String> imeis,String startTime,String endTime,Integer pageIndex, Integer pageSize);

    /**
     * 获取列表数量
     * @param carPowerStatisticsDto 充电统计dto
     * @return Integer
     */
    Integer getListCount(List<String> imeis,String startTime,String endTime);

    /**
     * TODO 这个接口需要修改成查询alarm的
     * 获取单个设备充电统计
     * @param imei imei号
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return CarPowerStatisticsVo
     */
    List<CarPowerStatisticsVo> getByImei(String imei, String startTime, String endTime);
    
}
