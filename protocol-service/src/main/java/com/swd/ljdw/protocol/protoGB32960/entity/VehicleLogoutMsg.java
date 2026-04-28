package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Builder;
import lombok.Data;

/**
 * 车辆登出消息 (0x04)
 *
 * @author ch
 * @since 2025/9/10
 */
@Data
@Builder
public class VehicleLogoutMsg{

    // 登出时间 6字节
    private String logoutTime;

    // 登出流水号 2字节
    private int logoutSequence;
}
