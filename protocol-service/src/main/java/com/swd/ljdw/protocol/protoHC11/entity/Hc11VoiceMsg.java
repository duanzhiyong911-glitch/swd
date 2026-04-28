package com.swd.ljdw.protocol.protoHC11.entity;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Hc11VoiceMsg {
    /**
     * imei
     */
    private String imei;
    /**
     * 文件总长度
     */
    private Integer totalFileLength;
    /**
     * 文件总包数
     */
    private Integer totalPackages;
    /**
     * 包序列
     */
    private Integer packetSequence;


    /**
     * 当前内容长度
     */
    private Integer curContentLength;
    /**
     * 内容
     */
    @JSONField(serialize = false)
    private byte[] voiceContent;

}
