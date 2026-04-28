package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/26 14:14
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteDeviceService.PATH)
public interface RemoteDeviceService {

    String PATH = "/device";

    /**
     * 新增设备
     * @param reqDto 设备入参
     * @return deviceId
     */
    @PostMapping("/save")
    JsonResult<Long> save(@RequestBody RemoteDeviceReqDto reqDto);

    /**
     * 根据imei号查询设备信息
     * @param imei imei号
     * @return RemoteDeviceResDto
     */
    @GetMapping("/selectByImei")
    JsonResult<RemoteDeviceResDto> selectByImei(@RequestParam("imei") String imei);

    /**
     * 通过设备id查询设备信息
     * @param deviceIds 设备id
     * @return 设备信息列表
     */
    @PostMapping("/selectByDeviceIds")
    JsonResult<List<RemoteDeviceResDto>> selectByDeviceIds(@RequestBody List<Long> deviceIds);

    /**
     * 根据设备id查询设备信息
     * @param deviceId 设备id
     * @return RemoteDeviceResDto
     */
    @GetMapping("/selectById")
    JsonResult<RemoteDeviceResDto> selectById(@RequestParam("deviceId") Long deviceId);

    /**
     * 通过用户id查询手机设备信息
     * @param userId 用户id
     * @return 设备信息
     */
    @GetMapping("/selectByUserId")
    JsonResult<RemoteDeviceResDto> selectPhoneByUserId(@RequestParam("userId") Long userId);

    /**
     * 根据id删除设备
     * @param id 主键id
     * @return Integer
     */
    @GetMapping("/deleteDeviceById")
    JsonResult<Integer> deleteDeviceById(@RequestParam("id") Long id);

    /**
     * 根据设备id查询imei号
     * @param deviceId 设备id
     * @return String
     */
    @GetMapping("/getImeiByDeviceId")
    JsonResult<String> getImeiByDeviceId(@RequestParam("deviceId") Long deviceId);

    @PostMapping("/saveDeviceInfo")
    JsonResult<Long> saveDeviceInfo(@RequestBody RemoteDeviceSaveDto remoteDeviceSaveDto);

    /**
     * 通过用户id查询手机设备信息
     * @param remoteMachineTypeReqDto 用户id
     * @return 设备信息
     */
    @PostMapping("/listMachineTypeByIds")
    JsonResult<List<RemoteMachineTypeResDto>> listMachineTypeByIds(@RequestBody RemoteMachineTypeReqDto remoteMachineTypeReqDto);

}
