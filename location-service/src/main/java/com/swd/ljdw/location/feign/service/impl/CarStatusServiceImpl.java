package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarStatusService;
import com.swd.ljdw.api.pojo.device.CarStatusResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.CarStatusConvertor;
import com.swd.ljdw.location.feign.dto.CarStatusDto;
import com.swd.ljdw.location.feign.service.CarStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class CarStatusServiceImpl implements CarStatusService {

    @Autowired
    private RemoteCarStatusService carStatusService;
    @Override
    public List<CarStatusDto> getStatusByCarIds(List<Long> targetCarIds, Integer mapType) {
        JsonResult<List<CarStatusResDto>> jsonResult = carStatusService.getStatusByCarIds(targetCarIds, mapType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarStatusConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }
}
