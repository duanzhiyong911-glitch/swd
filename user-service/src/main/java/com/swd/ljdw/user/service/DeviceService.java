package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.device.DeviceOverviewVo;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListReqDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.Device;

import java.util.List;

/**
 * @author zcone
 */
public interface DeviceService {

    /**
     * 根据设备id查询imei号
     * @param deviceId 设备id
     * @return String
     */
    String getImeiByDeviceId(Long deviceId);

    /**
     * 根据设备id查询设备信息
     * @param deviceId 设备id
     * @return Device
     */
    Device selectById(Long deviceId);

    List<Device> selectByDeviceIds(List<Long> deviceIds);

    /**
     * 根据imei号查询设备信息
     * @param imei imei号
     * @return Device
     */
    Device selectByImei(String imei);

    Device selectPhoneByUserId(Long userId);

    Long saveDeviceInfo(String phone, Long userId, String imei);

    int deleteDeviceById(Long deviceId);

    DeviceOverviewVo getDeviceOverview(TokenUser user, Long targetEntId);

    List<CountDeviceByParentLinkListResDto> countDeviceByParentLinkListApi(CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto);
}
