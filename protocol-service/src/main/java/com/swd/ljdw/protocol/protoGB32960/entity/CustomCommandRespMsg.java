package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Builder;
import lombok.Data;

/**
 * 自定义指令回复消息 (0x0C0)
 *
 * @author ch
 * @since 2025/9/10
 */
@Data
@Builder
public class CustomCommandRespMsg {

    // 登出时间 6字节
    private String time;

    // 流水号 2字节
    private int sequenceNumber;

    // 透传内容
    private String transparentContent;
}
