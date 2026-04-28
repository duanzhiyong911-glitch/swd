package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.dto.mid.Device;
import com.swd.ljdw.function.pack.entity.vo.version.VersionMachineTypeVO;

import java.util.List;

/**
 * @author zcone
 */
public interface DeviceService {

    /**
     * 根据imei号查询设备信息
     * @param imei imei号
     * @return Device
     */
    Device selectByImei(String imei);

    /**
     * 通过设备id查询设备信息
     * @param deviceIds 设备id
     * @return 设备信息列表
     */
    List<Device> selectByDeviceIds(List<Long> deviceIds);

    /**
     * 通过用户id查询手机设备信息
     * @param userId 用户id
     * @return 设备信息
     */
    Device selectPhoneByUserId(Long userId);

    List<VersionMachineTypeVO> listMachineTypeByIds(List<Integer> machineTypes);

}
