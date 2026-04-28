package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.dto.DeviceDto;

import java.util.List;

/**
 * @author admin
 */
public interface DeviceService {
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
    DeviceDto selectById(Long deviceId);

    /**
     * 通过imei查询设备信息
     * @param imei imei
     * @return 设备信息
     */
    DeviceDto selectByImei(String imei);

    DeviceDto selectPhoneByUserId(Long userId);
    JsonResult<List<RemoteCarResDto>> queryByEntIdAndGroupIdPage(Long deptId, Long groupId, Integer rowCount, Integer pageNO, List<Long> versionIds);
}
