package com.swd.ljdw.multimedia.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteOrderLogService;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.convertor.CarConvertor;
import com.swd.ljdw.multimedia.convertor.VideoListConvertor;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.CarImeiDto;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.service.feign.CarService;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private RemoteCarService remoteCarService;

    @Autowired
    private RemoteRemoteControlService remoteRemoteControlService;

    @Autowired
    private RemoteOrderLogService remoteOrderLogService;


    @Override
    public List<RemoteCarResDto> queryByCarIdBatch(List<Long> carIds) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIds);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByCarIds(reqDto);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

//    @Override
//    public List<RemoteCarResDto> getByObjectIds(RemoteCarReqDto remoteCarReqDto) {
//        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByObjectIds(remoteCarReqDto);
//        return Optional.of(jsonResult)
//                .map(JsonResult::getData)
//                .orElse(Collections.emptyList());
//    }

    @Override
    public CarDto getByImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByImeiFeign(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public Long getCarIdByImei(String imei) {
        JsonResult<Long> jsonResult = remoteCarService.getCarIdByImei(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public RemoteRemoteControlResDto remoteControl(RemoteRemoteControlReqDto remoteRemoteControlReqDto) {
        JsonResult<RemoteRemoteControlResDto> jsonResult = remoteRemoteControlService.controlResFeign(remoteRemoteControlReqDto);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public RemoteRemoteControlResDto remoteControlWithOutToken(RemoteRemoteControlReqDto remoteRemoteControlReqDto) {
        JsonResult<RemoteRemoteControlResDto> jsonResult = remoteRemoteControlService.controlsVideo(remoteRemoteControlReqDto);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }


    @Override
    public CarDto getCarDtoByCarId(Long deviceId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdServiceTime(deviceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public void updateAttachmentBatchId(RemoteAttachmentReqDto remoteAttachmentReqDto) {
        remoteOrderLogService.updateAttachmentBatchId(remoteAttachmentReqDto);
    }



    @Override
    public RemoteRemoteControlReqDto getRes(String serNO, Integer controlType) {
        JsonResult<RemoteRemoteControlReqDto> jsonResult = remoteRemoteControlService.getRes(serNO, controlType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public VideoList getVideoListRes(String serNO) {
        JsonResult<RemoteVideoResDto> jsonResult = remoteRemoteControlService.getVideoListRes(serNO);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(VideoListConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public Integer existsBound(Long userId, Long carId) {
        JsonResult<Integer> jsonResult = remoteCarService.existsBound(userId, carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    @Deprecated
    public List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long groupId,  boolean subFlag) {
//        RemoteCarsByDeptIdPageReqDto remoteCarsByDeptIdPageReqDto = new RemoteCarsByDeptIdPageReqDto();
//        remoteCarsByDeptIdPageReqDto.setDeptId(deptId);
//        remoteCarsByDeptIdPageReqDto.setCarGroupId(groupId);
//        remoteCarsByDeptIdPageReqDto.setPageIndex(pageNO);
//        remoteCarsByDeptIdPageReqDto.setPageSize(rowCount);

        JsonResult<List<Long>> jsonResult = remoteCarService.queryAllCarIdsByEntIdAndGroupId(entId, groupId, subFlag);
//        List<RemoteCarResDto> dtoList = jsonResult.getData();
//        List<CarVo> carVoList = CarConvertor.INSTANCE.dtoListToVoList(dtoList);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<String> getDirectlyImeiList(TokenUser user) {
        JsonResult<List<String>> jsonResult = remoteCarService.getDirectlyImeiList(user);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public List<CarDto> queryByMachineNameOrImei(String searchValue) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryByMachineNameOrImei(searchValue);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(null);
    }

    @Override
    public Integer getActiveCountDeviceByMachineType(List<Integer> machineTypeIds) {
        return remoteCarService.getActiveCountDeviceByMachineType(machineTypeIds);
    }

    @Override
    public List<CarImeiDto> getActivateDeviceByMachineType(Map<String, Object> page) {
        List<RemoteCarImeiDto> activateDeviceByMachineType = remoteCarService.getActivateDeviceByMachineType(page);
        return Optional.ofNullable(activateDeviceByMachineType)
                .map(CarConvertor.INSTANCE::remoteCarImeiToDto)
                .orElse(null);
    }
    
    @Override
    public List<com.swd.ljdw.api.pojo.location.third.CarDto> listCarDtoByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId) {
        RemotePunchRecordReqDto reqDto = new RemotePunchRecordReqDto(machineTypes, entId, active, subFlag, groupId);
        JsonResult<RemoteListCarDtoByMachineTypeResDto> jsonResult = remoteCarService.listCarDtoByMachineType(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteListCarDtoByMachineTypeResDto::getCarDtoList)
                .orElse(Collections.emptyList());
    }
}
