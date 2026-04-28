package com.swd.ljdw.multimedia.service.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteMachineAlarmService;
import com.swd.ljdw.api.pojo.alarm.GetEventListDto;
import com.swd.ljdw.api.pojo.alarm.GetEventListPageDto;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.convertor.MachineAlarmConvertor;
import com.swd.ljdw.multimedia.entity.dto.MachineAlarmDto;
import com.swd.ljdw.multimedia.entity.dto.MachineAlarmPageDto;
import com.swd.ljdw.multimedia.entity.dto.req.EventCenterReqDto;
import com.swd.ljdw.multimedia.service.feign.MachineAlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class MachineAlarmServiceImpl implements MachineAlarmService {

    @Autowired
    private RemoteMachineAlarmService remoteMachineAlarmService;


    @Override
    public List<MachineAlarmDto> getEventList(GetEventListDto getEventListDto) {
        JsonResult<List<MachineAlarmVo>> jsonResult = remoteMachineAlarmService.getEventList(getEventListDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(MachineAlarmConvertor.INSTANCE::MachineAlarmDtoToRemoteMachineAlarmVo)
                .orElse(Collections.emptyList());
    }

    @Override
    public MachineAlarmPageDto getEventListByPage(GetEventListPageDto getEventListPageDto) {
        JsonResult<List<MachineAlarmVo>> jsonResult = remoteMachineAlarmService.getEventListPage(getEventListPageDto);

        if (jsonResult != null) {
            MachineAlarmPageDto machineAlarmPageDto = new MachineAlarmPageDto();
            machineAlarmPageDto.setTotal(jsonResult.getTotal());
            List<MachineAlarmVo> data = jsonResult.getData();
            List<MachineAlarmDto> machineAlarmDtos1 = MachineAlarmConvertor.INSTANCE.MachineAlarmDtoToRemoteMachineAlarmVo(data);
            machineAlarmPageDto.setMachineAlarmDtos(machineAlarmDtos1);
            return machineAlarmPageDto;
        }
        return null;
    }

    @Override
    public int getEventListTotal(GetEventListPageDto getEventListPageDto) {
        JsonResult<Integer> jsonResult = remoteMachineAlarmService.getEventListTotal(getEventListPageDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }
    
    @Override
    public List<Long> getExitCarIds(GetEventListPageDto reqDto) {
        return remoteMachineAlarmService.getExitCarIds(reqDto).getData();
    }
    
}
