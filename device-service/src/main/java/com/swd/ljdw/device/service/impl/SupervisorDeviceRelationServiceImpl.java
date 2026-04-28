package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.user.supervisor.RemoteSupervisorDto;
import com.swd.ljdw.device.entity.SupervisorDeviceRelation;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.SupervisorDeviceQueryDto;
import com.swd.ljdw.device.entity.dto.res.SupervisorDeviceOverviewDto;
import com.swd.ljdw.device.mapper.core.SupervisorDeviceRelationDao;
import com.swd.ljdw.device.service.SupervisorDeviceRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/6/23
 */
@Service
public class SupervisorDeviceRelationServiceImpl extends ServiceImpl<SupervisorDeviceRelationDao, SupervisorDeviceRelation>
        implements SupervisorDeviceRelationService {

    @Autowired
    private SupervisorDeviceRelationDao supervisorDeviceRelationDao;

    @Override
    public List<SupervisorDeviceOverviewDto> queryOverview(SupervisorDeviceQueryDto queryDto, List<RemoteSupervisorDto> supervisors) {
        List<Long> supervisorEmpIds = supervisors.stream().map(RemoteSupervisorDto::getSupervisorEmpId).collect(Collectors.toList());
        Map<String, SupervisorDeviceOverviewDto> empId2OverviewDto = supervisorDeviceRelationDao.overview(supervisorEmpIds).stream()
                .collect(Collectors.toMap(SupervisorDeviceOverviewDto::getSupervisorEmpId, Function.identity()));
        return supervisors.stream()
                .map(v -> {
                    SupervisorDeviceOverviewDto overviewDto = empId2OverviewDto.get(v.getSupervisorEmpId().toString());
                    return SupervisorDeviceOverviewDto.builder()
                            .supervisorEmpId(String.valueOf(v.getSupervisorEmpId()))
                            .supervisorNickName(v.getSupervisorNickName())
                            .supervisorUserName(v.getSupervisorUserName())
                            .deviceCount(Objects.isNull(overviewDto) ? 0 : overviewDto.getDeviceCount())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<CarDto> getFicMonitorCarsByUserId(Long userId, Integer activeFlag, int limitSize) {
        return supervisorDeviceRelationDao.getFicMonitorCarsByUserId(userId, activeFlag, limitSize);
    }

    @Override
    public void deleteByCarId(Long carId) {
        QueryWrapper<SupervisorDeviceRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("car_id", carId);
        supervisorDeviceRelationDao.delete(queryWrapper);
    }
}
