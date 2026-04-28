package com.swd.ljdw.protocol.protoHC11.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MsgHeader {
    /**
     * 消息ID(协议号)
     */
    private Object msgId;
    /**
     * 消息体长度
     */
    private int msgBodyLength;
    /**
     * 设备ID
     */
    private String deviceId;
}
