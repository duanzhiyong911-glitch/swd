package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorDto;
import com.swd.ljdw.device.entity.SupervisorDeviceRelation;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceQueryDto;
import com.swd.ljdw.device.entity.dto.res.SupervisorDeviceOverviewDto;

import java.util.List;

/**
 * @author lrk
 * @date 2025/6/19
 */
public interface SupervisorDeviceRelationService extends IService<SupervisorDeviceRelation> {

    List<SupervisorDeviceOverviewDto> queryOverview(SupervisorDeviceQueryDto queryDto, List<RemoteSupervisorDto> supervisors);

    List<CarDto> getFicMonitorCarsByUserId(Long userId, Integer activeFlag, int limitSize);

    void deleteByCarId(Long carId);
}
