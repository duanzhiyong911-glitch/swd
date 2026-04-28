package com.swd.ljdw.protocol.protoHC11.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TimingMsg {
    /**
     * 设备id
     */
    private String deviceId;

}
