package com.swd.ljdw.general.feign.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.pojo.RemoteCarUserReqDto;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.convertor.CarConvertor;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.CarSta;
import com.swd.ljdw.general.entity.pojo.CarUserDTO;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.util.BeanUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class CarServiceImpl implements CarService {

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
    public List<CarDto> getByImeis(List<String> imeis) {
        RemoteCarImeiReqDto reqDto = new RemoteCarImeiReqDto();
        reqDto.setImeis(imeis);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByImeis(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteCarResDtoListToCarDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public CarDto getByCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdFeign(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteCarResDtoToCarDto)
                .orElse(null);
    }

    @Override
    public CarDto getOpenCarByCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getOpenCarByCarId(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteCarResDtoToCarDto)
                .orElse(null);
    }

    @Override
    public CarDto getByCarIdServiceTime(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdServiceTime(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteCarResDtoToCarDto)
                .orElse(null);
    }

    @Override
    public List<CarDto> queryByEntIdAndGroupIdPage(Long entId, Long carGroupId) {
        RemoteCarsByEntIdPageReqDto dto = new RemoteCarsByEntIdPageReqDto();
        dto.setEntId(entId);
        dto.setCarGroupId(carGroupId);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryByEntIdAndGroupIdPage(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteCarResDtoListToCarDtoList)
                .orElse(null);
    }

    @Override
    public List<CarUserDTO> getCarUserBatchByImei(List<String> imeis) {
        return null;
    }

    @Override
    public List<CarUserDTO> listCarUserBatchByImei (List<String> imeiList) {
        if (CollectionUtils.isEmpty(imeiList)) {
            return Collections.emptyList();
        }
        JsonResult<List<RemoteCarUserDTO>> jsonResult = remoteCarService.listCarUserBatchByImei(new RemoteCarUserReqDto().setImeiList(imeiList));
        return Optional
                .ofNullable(jsonResult)
                .map(json -> JSON.parseArray(JSON.toJSONString(json.getData()), CarUserDTO.class))
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteCarResDto> getCarsByUser(RemoteCarsByUserReqDto remoteCarsByUserReqDto) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsByUser(remoteCarsByUserReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteCarResDto> getCarsByEnt(RemoteCarsByDeptReqDto remoteCarsByDeptReqDto) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsByEnt(remoteCarsByDeptReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public CarSta queryOfflineCarSingle(Long carId, Integer startTime, Integer endTime) {
        JsonResult<RemoteCarStaVo> jsonResult = remoteCarService.queryOfflineCarSingle(carId, startTime, endTime);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToEntity(val, CarSta.class))
                .orElse(null);
    }

    @Override
    public CarDto fillCarInfo(CarDto car) {
        com.swd.ljdw.api.pojo.location.third.CarDto carDto = cn.hutool.core.bean.BeanUtil.copyProperties(car, com.swd.ljdw.api.pojo.location.third.CarDto.class);
        JsonResult<com.swd.ljdw.api.pojo.location.third.CarDto> jsonResult = remoteCarService.fillCarInfo(carDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(item->cn.hutool.core.bean.BeanUtil.copyProperties(item, CarDto.class))
                .orElse(null);
    }

    @Override
    public CarStatusDto getCarStatusByImei(String imei, Integer mapOri) {
        JsonResult<CarStatusDto> jsonResult = remoteCarService.getCarStatusByImei(imei, mapOri);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CarDto> getByUserId(Long entId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByUserId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(item->cn.hutool.core.bean.BeanUtil.copyToList(item, CarDto.class))
                .orElse(null);
    }

    @Override
    public com.swd.ljdw.api.pojo.device.api.CarDto infoForApi(Long carId) {
        JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> jsonResult = remoteCarService.infoForApi(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
