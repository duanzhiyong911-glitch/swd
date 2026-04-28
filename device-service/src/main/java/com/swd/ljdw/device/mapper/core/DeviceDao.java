package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.dto.mid.EntStockCountDto;
import com.swd.ljdw.device.entity.pojo.Device;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Jaffer
 */
@Mapper
public interface DeviceDao extends BaseMapper<Device> {
    /**
     * 通过设备Id查询
     * @param deviceIds 设备Id
     * @return 设备信息列表
     */
    List<Device> selectByDeviceIds(@Param("deviceIds") List<Long> deviceIds);

    /**
     * 通过设备id查询imei
     * @param deviceId 设备id
     * @return imei
     */
    String getImeiByDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 通过设备Id查询设备信息
     * @param deviceId 设备id
     * @return 设备信息
     */
    Device selectByDeviceId(@Param("deviceId") Long deviceId);
    /**
     * 通过用户id查询手机设备信息
     * @param userId 用户id
     * @return 设备信息
     */
    Device selectPhoneByUserId(@Param("userId") Long userId);

    Integer getNotUsedCount(List<Long> entIdList);

    Integer getExpiredCount(List<Long> entIdList);

    Integer getOnlineCount(List<Long> entIdList);

    List<EntStockCountDto> getStockCount(List<Long> entIdList);
}
