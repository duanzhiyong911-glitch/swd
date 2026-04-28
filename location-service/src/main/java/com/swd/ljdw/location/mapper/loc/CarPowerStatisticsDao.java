package com.swd.ljdw.location.mapper.loc;

import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsDto;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsVo;
import com.swd.ljdw.location.entity.po.CarPowerStatistics;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 使用alarm模块的car_power_statistics
 * @Description 车辆充电统计dao
 * @Author ZCone
 * @Since 2023/5/24 9:35
 */
@Deprecated
public interface CarPowerStatisticsDao {

    /**
     * 获取列表
     * @param carPowerStatisticsDto 充电统计dto
     * @return CarPowerStatisticsVo
     */
    List<CarPowerStatisticsVo> getList(@Param("imeis")List<String> imeis,@Param("startTime")String startTime,@Param("endTime")String endTime,@Param("offset")Integer offset,@Param("pageSize")Integer pageSize);

    /**
     * 获取列表数量
     * @param carPowerStatisticsDto 充电统计dto
     * @return Integer
     */
    Integer getListCount(@Param("imeis") List<String> imeis,@Param("startTime")String startTime,@Param("endTime")String endTime);

    /**
     * 获取单个设备充电统计
     * @param imei imei号
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return CarPowerStatisticsVo
     */
    List<CarPowerStatisticsVo> getByImei(@Param("imei") String imei, @Param("startTime") String startTime, @Param("endTime") String endTime);

    void insert(@Param("carPowerStatistics") CarPowerStatistics carPowerStatistics);
}
