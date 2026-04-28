package com.swd.ljdw.protocol.protoHC11.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Hc11VoiceRespMsg {

    private String deviceId;
    /**
     * 包序列
     */
    private Integer packetSequence;

//    private byte[] packetSequence;
}
