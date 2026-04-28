package com.swd.ljdw.function.pack.service.feign.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteDeviceService;
import com.swd.ljdw.api.pojo.device.RemoteDeviceResDto;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeReqDto;
import com.swd.ljdw.api.pojo.device.RemoteMachineTypeResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.DeviceConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.Device;
import com.swd.ljdw.function.pack.entity.vo.version.VersionMachineTypeVO;
import com.swd.ljdw.function.pack.service.feign.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class DeviceServiceImpl implements DeviceService {

    @Autowired
    private RemoteDeviceService remoteDeviceService;

    @Override
    public Device selectByImei(String imei) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectByImei(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::resDtoToPo)
                .orElse(null);
    }

    @Override
    public List<Device> selectByDeviceIds(List<Long> deviceIds) {
        JsonResult<List<RemoteDeviceResDto>> jsonResult = remoteDeviceService.selectByDeviceIds(deviceIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::resDtoListToPoList)
                .orElse(null);
    }

    @Override
    public Device selectPhoneByUserId(Long userId) {
        JsonResult<RemoteDeviceResDto> jsonResult = remoteDeviceService.selectPhoneByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(DeviceConvertor.INSTANCE::resDtoToPo)
                .orElse(null);
    }

    @Override
    public List<VersionMachineTypeVO> listMachineTypeByIds(List<Integer> machineTypes) {
        RemoteMachineTypeReqDto remoteMachineTypeReqDto = new RemoteMachineTypeReqDto();
        remoteMachineTypeReqDto.setMachineTypeIds(machineTypes);
        JsonResult<List<RemoteMachineTypeResDto>> jsonResult = remoteDeviceService.listMachineTypeByIds(remoteMachineTypeReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(item->BeanUtil.copyToList(item,VersionMachineTypeVO.class))
                .orElse(null);
    }


}
