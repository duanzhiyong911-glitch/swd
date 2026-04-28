package com.swd.ljdw.location.feign.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemoteMachineAlarmService;
import com.swd.ljdw.api.pojo.alarm.GetAlarmCountByCarIdsDto;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.api.pojo.alarm.StaGroupAlarmTypeByCarsDto;
import com.swd.ljdw.api.pojo.alarm.StaGroupAlarmTypeByCarsVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.dto.AlarmCarStaDto;
import com.swd.ljdw.location.feign.service.MachineAlarmService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class MachineAlarmServiceImpl implements MachineAlarmService {

    @Autowired
    private RemoteMachineAlarmService machineAlarmService;
    @Override
    public Integer getAlarmCountByCarIds(List<Long> carIds, String startTime, String endTime) {
        GetAlarmCountByCarIdsDto getAlarmCountByCarIdsDto = new GetAlarmCountByCarIdsDto();
        getAlarmCountByCarIdsDto.setCarIds(carIds);
        getAlarmCountByCarIdsDto.setStartTime(startTime);
        getAlarmCountByCarIdsDto.setEndTime(endTime);
        JsonResult<Integer> jsonResult = machineAlarmService.getAlarmCountByCarIds(getAlarmCountByCarIdsDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public List<AlarmCarStaDto> staGroupAlarmTypeByCar(List<Integer> alarmTypes,Long carId, String startTime, String endTime) {
        return this.staGroupAlarmTypeByCars(alarmTypes, Collections.singletonList(carId), startTime, endTime);
    }

    @Override
    public List<AlarmCarStaDto> staGroupAlarmTypeByCars(List<Integer> alarmTypes, List<Long> carIds, String startTime, String endTime) {
        if (CollectionUtils.isEmpty(carIds)||CollectionUtils.isEmpty(alarmTypes)){
            return Collections.emptyList();
        }
        JsonResult<List<StaGroupAlarmTypeByCarsVo>> jsonResult = machineAlarmService.staGroupAlarmTypeByCars(
                StaGroupAlarmTypeByCarsDto
                        .builder()
                        .alarmTypes(alarmTypes)
                        .carIds(carIds)
                        .startTime(startTime)
                        .endTime(endTime)
                        .build()
        );
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, AlarmCarStaDto.class))
                .orElse(Collections.EMPTY_LIST);

    }
    
    @Override
    public List<MachineAlarmVo> staMachineAlarmByCarsAndType(List<Integer> alarmTypes, List<Long> carIds, String startTime, String endTime) {
        if (CollectionUtils.isEmpty(carIds)||CollectionUtils.isEmpty(alarmTypes)){
            return Collections.emptyList();
        }
        JsonResult<List<MachineAlarmVo>> jsonResult = machineAlarmService.staMachineAlarmByCarsAndType(
                StaGroupAlarmTypeByCarsDto
                        .builder()
                        .alarmTypes(alarmTypes)
                        .carIds(carIds)
                        .startTime(startTime)
                        .endTime(endTime)
                        .build()
        );
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.EMPTY_LIST);
        
    }
}
