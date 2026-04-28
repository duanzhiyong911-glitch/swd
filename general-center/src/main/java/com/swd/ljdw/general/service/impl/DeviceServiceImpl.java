package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.pojo.device.RemoteCarIdReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.convertor.CarConvertor;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/8/28
 */
@Service
public class DeviceServiceImpl implements DeviceService {
    @Autowired
    private RemoteCarService remoteCarService;

    @Override
    public CarDto getByImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByImeiFeign(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteCarResDtoToCarDto)
                .orElse(null);
    }

    @Override
    public List<CarDto> getByCarIds(List<Long> carIdList) {
        if (CollectionUtils.isEmpty(carIdList)) {
            return Collections.emptyList();
        }
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIdList);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByCarIds(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteCarResDtoListToCarDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public CarDto getByCarId(Long carId) {
        List<CarDto> carVoList = getByCarIds(Collections.singletonList(carId));
        return Optional.ofNullable(carVoList)
                .map(CollectionUtils::firstElement)
                .orElse(null);
    }
}
