package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Builder;
import lombok.Data;

/**
 * 车辆登入消息 (0x01)
 *
 * @author ch
 * @since 2025/9/10
 */
@Data
@Builder
public class VehicleLoginMsg {
    // 唯一标识
    private String imei;

    // 登入时间 6字节
    private String loginTime;

    // 登入流水号 2字节
    private int loginSequence;

    // IC卡读取状态 1字节
    private String iccid;


}
