package com.swd.ljdw.protocol.protoTeltonika.entity;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

@Data
public class ReplyMessage {

    // 消息体字节数组
    @JSONField(serialize = false)
    protected byte[] msgBodyBytes;
    //原始报文
    @JSONField(serialize = false)
    protected byte[] originalBytes;
}
