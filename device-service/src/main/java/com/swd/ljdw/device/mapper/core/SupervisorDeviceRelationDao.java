package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.SupervisorDeviceRelation;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.res.SupervisorDeviceOverviewDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lrk
 * @date 2025/6/19
 */
public interface SupervisorDeviceRelationDao  extends BaseMapper<SupervisorDeviceRelation> {

    List<SupervisorDeviceOverviewDto> overview(@Param("supervisorEmpIds") List<Long> supervisorEmpIds);

    void insertIgnore(@Param("relations") List<SupervisorDeviceRelation> relations);

    List<CarDto> getFicMonitorCarsByUserId(@Param("supervisorEmpId") Long userId, @Param("activeFlag") Integer activeFlag, @Param("limitSize") int limitSize);

    void updateMachineName(@Param("carId") Long carId, @Param("machineName") String machineName);

    void updateMachineNameBatch(@Param("relations") List<SupervisorDeviceRelation> relations);
}
