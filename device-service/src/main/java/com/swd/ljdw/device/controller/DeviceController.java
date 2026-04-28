package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.feign.device.RemoteDeviceService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.Device;
import com.swd.ljdw.device.service.DeviceService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/26 14:21
 */
@Api(tags = "设备")
@RestController
@RequestMapping(RemoteDeviceService.PATH)
public class DeviceController extends AbstractController implements RemoteDeviceService {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private MachineTypeService machineTypeService;

    @Override
    @PostMapping("/save")
    public JsonResult<Long> save(@RequestBody RemoteDeviceReqDto reqDto) {
        LambdaQueryWrapper<Device> queryWrapper = Wrappers.lambdaQuery(Device.class)
                .eq(Device::getImei, reqDto.getImei())
                .eq(Device::getDeleted, 0);
        Device one = deviceService.getOne(queryWrapper);
        if (Objects.nonNull(one)) {
            return JsonResponseUtil.succ(one.getId());
        }
        Device device = BeanUtil.copyToEntity(reqDto, Device.class);
        deviceService.save(device);
        return JsonResponseUtil.succ(device.getId());
    }

    @Override
    @GetMapping("/selectByImei")
    public JsonResult<RemoteDeviceResDto> selectByImei(@RequestParam("imei") String imei) {
        Device device = deviceService.selectByImei(imei);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(device, RemoteDeviceResDto.class));
    }

    @Override
    @PostMapping("/selectByDeviceIds")
    public JsonResult<List<RemoteDeviceResDto>> selectByDeviceIds(@RequestBody List<Long> deviceIds) {
        List<Device> devices = deviceService.selectByDeviceIds(deviceIds);
        return JsonResponseUtil.succ(BeanUtil.copyToList(devices, RemoteDeviceResDto.class));
    }

    @Override
    @GetMapping("/selectById")
    public JsonResult<RemoteDeviceResDto> selectById(Long deviceId) {
        Device device = deviceService.selectById(deviceId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(device, RemoteDeviceResDto.class));
    }

    @Override
    @GetMapping("/selectByUserId")
    public JsonResult<RemoteDeviceResDto> selectPhoneByUserId(@RequestParam Long userId) {
        Device device = deviceService.selectPhoneByUserId(userId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(device, RemoteDeviceResDto.class));
    }

    @Override
    @GetMapping("/deleteDeviceById")
    public JsonResult<Integer> deleteDeviceById(@RequestParam Long id) {
        return JsonResponseUtil.succ(deviceService.deleteDeviceById(id));
    }

    @Override
    @GetMapping("/getImeiByDeviceId")
    public JsonResult<String> getImeiByDeviceId(Long deviceId) {
        return JsonResponseUtil.succ(deviceService.getImeiByDeviceId(deviceId));
    }

    @Override
    @PostMapping("/saveDeviceInfo")
    public JsonResult<Long> saveDeviceInfo(@RequestBody RemoteDeviceSaveDto saveDto) {
        Long deviceId = deviceService.saveDeviceInfo(saveDto.getPhone(), saveDto.getUserId(), saveDto.getImei());
        return JsonResponseUtil.succ(deviceId);
    }

    @Override
    @PostMapping("/listMachineTypeByIds")
    public JsonResult<List<RemoteMachineTypeResDto>> listMachineTypeByIds(@RequestBody RemoteMachineTypeReqDto remoteMachineTypeReqDto) {
        List<MachineType> machineTypeList = machineTypeService.getByMachineTypeIds(remoteMachineTypeReqDto.getMachineTypeIds());
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(machineTypeList, RemoteMachineTypeResDto.class));
    }

}
