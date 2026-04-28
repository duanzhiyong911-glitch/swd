package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarOilService;
import com.swd.ljdw.api.pojo.device.RemoteCarOilResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.CarOilConvertor;
import com.swd.ljdw.location.feign.dto.CarOilDto;
import com.swd.ljdw.location.feign.service.CarOilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CarOilServiceImpl implements CarOilService {
    
    @Autowired
    private RemoteCarOilService remoteCarOilService;

    @Override
    public CarOilDto getByCarId(Long carId) {
        JsonResult<RemoteCarOilResDto> jsonResult = remoteCarOilService.getByCarIdFeign(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarOilConvertor.INSTANCE::remoteResDtoToDto)
                .orElse(null);
    }
}
