package com.swd.ljdw.alarm.feign.impl;

import com.swd.ljdw.alarm.convertor.CarConvertor;
import com.swd.ljdw.alarm.convertor.CarGroupConvertor;
import com.swd.ljdw.alarm.entity.dto.res.CarGroupVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.TemperatureHumidityAlarm;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteLabelService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private RemoteCarService carService;
    @Autowired
    private RemoteLabelService labelService;

    @Override
    public CarDto getByCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getByCarIdFeign(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteResDtoToDto)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }
    
    @Override
    public List<CarVo> getByCarIds(List<Long> carIds) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getBaseByCarIds(new RemoteCarIdReqDto(carIds));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }
    
    @Override
    public JsonResult<Long> getCarIdByImei(String imei) {
        return carService.getCarIdByImei(imei);
    }
    
    /**
     * 根据部门id和组id查找车辆
     *
     * @param targetDeptId
     * @param groupId
     * @return
     */
    @Override
    public List<CarVo> getByObjectIdAndGroupId(Long objectId, Integer objectType, Long groupId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.queryByUserIdAndGroupIdPage(new RemoteCarsByUserIdPageReqDto(objectId, objectType, groupId, null, null, null));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }
    
    @Override
    public CarGroupVo getCarGroupById(Long groupId) {
        JsonResult<RemoteGetCarGroupResDto> jsonResult = carService.getCarGroupById(groupId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarGroupConvertor.INSTANCE::dtoToVo)
                .orElse(null);
    }
    
    @Override
    public RemoteTemperatureHumidityAlarmDto checkTempAvg(RemoteTemperatureHumidityAlarmDto alarmDetail, Integer mapType) {
        alarmDetail.setMapType(mapType);
        return labelService.checkTempAvg(alarmDetail);
    }

    @Override
    public Integer getCarIdsByMachineTypesCount(List<Integer> machineTypes) {
        return carService.getCarIdsByMachineTypesCount(new RemoteMachineTypesReqDto(machineTypes));
    }

    @Override
    public List<RemoteCarResDto> getCarIdsByMachineTypes(List<Integer> machineTypes, Integer offset, Integer pageSize) {
        return carService.getCarIdsByMachineTypes(new RemoteMachineTypesReqDto(machineTypes, offset, pageSize));
    }
    
}
