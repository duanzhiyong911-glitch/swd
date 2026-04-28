package com.swd.ljdw.function.pack.entity.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 监控返回（首页）
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -06-15 15:06:31
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceMonitorVO {
    /**
     * 自己
     */
    private DeviceAndStatusVO own;
    /**
     * 好友
     */
    private List<DeviceAndStatusVO> friends;
    /**
     * 设备
     */
    private List<DeviceAndStatusVO> devices;
}
