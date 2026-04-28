package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteMachineTypeService;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.MachineTypeConvertor;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeDto;
import com.swd.ljdw.user.entity.pojo.MachineType;
import com.swd.ljdw.user.service.MachineTypeService;
import com.swd.ljdw.user.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service("machineTypeService")
public class MachineTypeServiceImpl implements MachineTypeService {

    @Autowired
    private RemoteMachineTypeService remoteMachineTypeService;

    @Override
    public List<MachineType> getAll() {
        JsonResult<List<RemoteMachineTypeResDto>> jsonResult = remoteMachineTypeService.getAll();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, MachineType.class))
                .orElse(Collections.emptyList());
    }

    @Override
    public MachineTypeDto getByMachineTypeId(Integer machineTypeId) {
        JsonResult<RemoteMachineTypeResDto> jsonResult = remoteMachineTypeService.getByIdWithoutBuzType(machineTypeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(MachineTypeConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

}  