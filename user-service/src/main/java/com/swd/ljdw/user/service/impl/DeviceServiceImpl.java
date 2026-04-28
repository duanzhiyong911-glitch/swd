package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteDeviceService;
import com.swd.ljdw.api.pojo.device.DeviceOverviewVo;
import com.swd.ljdw.api.pojo.device.RemoteDeviceResDto;
import com.swd.ljdw.api.pojo.device.RemoteDeviceSaveDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListReqDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.DeviceConvertor;
import com.swd.ljdw.user.entity.pojo.Device;
import com.swd.ljdw.user.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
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
                .orElse("");
    }

    @Override
    public Device selectById(Long deviceId) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectById(deviceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::remoteResDtoToPo)
                .orElse(null);
    }

    @Override
    public List<Device> selectByDeviceIds(List<Long> deviceIds) {
        JsonResult<List<RemoteDeviceResDto>> jsonResult = remoteDeviceService.selectByDeviceIds(deviceIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::remoteResDtoListToPoList)
                .orElse(null);
    }

    @Override
    public Device selectByImei(String imei) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectByImei(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::remoteResDtoToPo)
                .orElse(null);
    }

    @Override
    public Device selectPhoneByUserId(Long userId) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectPhoneByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::remoteResDtoToPo)
                .orElse(null);
    }

    @Override
    public Long saveDeviceInfo(String phone, Long userId, String imei) {
        RemoteDeviceSaveDto saveDto = new RemoteDeviceSaveDto(phone, userId, imei);
        JsonResult<Long> jsonResult = remoteDeviceService.saveDeviceInfo(saveDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public int deleteDeviceById(Long deviceId) {
        JsonResult<Integer> jsonResult = remoteDeviceService.deleteDeviceById(deviceId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public DeviceOverviewVo getDeviceOverview(TokenUser user, Long targetEntId) {
        JsonResult<DeviceOverviewVo> jsonResult = remoteCarService.getDeviceOverview(user, targetEntId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CountDeviceByParentLinkListResDto> countDeviceByParentLinkListApi(CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto) {
        JsonResult<List<CountDeviceByParentLinkListResDto>> jsonResult = remoteCarService.countDeviceByParentLinkListApi(countDeviceByParentLinkListReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

}
