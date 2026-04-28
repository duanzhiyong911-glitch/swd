package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteMachineTypeService;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.MachineType;
import com.swd.ljdw.general.feign.MachineTypeService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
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
    public List<MachineType> getAllByBuzType(Integer buzType) {
        JsonResult<List<RemoteMachineTypeResDto>> jsonResult = remoteMachineTypeService.getAllByBuzType(buzType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, MachineType.class))
                .orElse(Collections.emptyList());
    }

}
