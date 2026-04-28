package com.swd.ljdw.protocol.protoHC11.entity;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class PackageData {
    /**
     * 消息头
     */
    protected MsgHeader msgHeader;
    /**
     * 消息体字节数组
     */
    @JSONField(serialize = false)
    protected byte[] msgBodyBytes;
    /**
     * 原始报文
     */
    @JSONField(serialize = false)
    protected byte[] originalBytes;
}
