package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteDeviceService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByEntIdPageReqDto;
import com.swd.ljdw.api.pojo.device.RemoteDeviceResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.convertor.DeviceConvertor;
import com.swd.ljdw.location.feign.dto.DeviceDto;
import com.swd.ljdw.location.feign.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeviceServiceImpl implements DeviceService {


    @Autowired
    private RemoteDeviceService remoteDeviceService;
    @Autowired
    private RemoteCarService remoteCarService;

    @Override
    public String getImeiByDeviceId(Long deviceId) {
        JsonResult<String> jsonResult = remoteDeviceService.getImeiByDeviceId(deviceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public DeviceDto selectById(Long deviceId) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectById(deviceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::remoteDto2Dto)
                .orElse(null);
    }

    @Override
    public DeviceDto selectByImei(String imei) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectByImei(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::remoteDto2Dto)
                .orElse(null);
    }

    @Override
    public DeviceDto selectPhoneByUserId(Long userId) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectPhoneByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::remoteDto2Dto)
                .orElse(null);
    }


    public JsonResult<List<RemoteCarResDto>> queryByEntIdAndGroupIdPage(Long entId, Long groupId, Integer rowCount, Integer pageNO, List<Long> versionIds) {
        RemoteCarsByEntIdPageReqDto remoteCarsByDeptIdPageReqDto = new RemoteCarsByEntIdPageReqDto();
        remoteCarsByDeptIdPageReqDto.setEntId(entId);
        remoteCarsByDeptIdPageReqDto.setCarGroupId(groupId);
        remoteCarsByDeptIdPageReqDto.setPageIndex(pageNO);
        remoteCarsByDeptIdPageReqDto.setPageSize(rowCount);
        remoteCarsByDeptIdPageReqDto.setVersionIds(versionIds);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryByEntIdAndGroupIdPage(remoteCarsByDeptIdPageReqDto);
        List<RemoteCarResDto> dtoList = jsonResult.getData();
//        List<CarVo> carVoList = CarConvertor.INSTANCE.dtoListToVoList(dtoList);
        return JsonResponseUtil.succ(dtoList, jsonResult.getTotal());
    }

}
