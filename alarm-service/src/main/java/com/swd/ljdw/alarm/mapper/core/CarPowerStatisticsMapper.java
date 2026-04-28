package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.res.CarPowerStatisticsVo;
import com.swd.ljdw.alarm.entity.po.CarPowerStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description 车辆电量统计dao
 * @Author ZCone
 * @Since 2023/5/24 9:35
 */
@Mapper
public interface CarPowerStatisticsMapper {

    /**
     * 新增
     * @param carPowerStatistics 车辆电量统计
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
    CarPowerStatistics getByImeiLimit(@Param("imei") String imei);

    IPage<CarPowerStatistics> getList(Page<CarPowerStatistics> page, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("imeis") List<String> imeis);

    void updateExperienceAccountStatTime(@Param("chargingStartTime") String chargingStartTime, @Param("imeiPrefix") String imeiPrefix);

    /**
     * 获取单个设备充电统计
     * @param imei imei号
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return CarPowerStatisticsVo
     */
    List<CarPowerStatistics> getByImei(@Param("imei") String imei, @Param("startTime") String startTime, @Param("endTime") String endTime);

}
