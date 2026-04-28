package com.swd.ljdw.protocol.protoHC11.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Hc11CommandRespMsg {
    private String imei;
    private String msg;
}
