package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.device.entity.pojo.Device;

import java.util.List;

/**
 * @author admin
 */
public interface DeviceService extends IService<Device> {

    /**
     * 通过设备id查询设备信息
     * @param deviceIds 设备id
     * @return 设备信息列表
     */
    List<Device> selectByDeviceIds(List<Long> deviceIds);

    /**
     * 通过设备Id查询imei
     * @param deviceId 设备id
     * @return imei
     */
    String getImeiByDeviceId(Long deviceId);

    /**
     * 通过设备Id查询设备信息
     * @param deviceId 设备id
     * @return 设备信息
     */
    Device selectById(Long deviceId);

    /**
     * 通过用户id查询手机设备信息
     * @param userId 用户id
     * @return 设备信息
     */
    Device selectPhoneByUserId(Long userId);

    /**
     * 根据id删除设备
     * @param id
     * @return
     */
    Integer deleteDeviceById(Long id);

    /**
     * 根据imei号查询设备信息
     * @param imei imei号
     * @return Device
     */
    Device selectByImei(String imei);

    Long saveDeviceInfo(String phone, Long userId, String imei);

}
