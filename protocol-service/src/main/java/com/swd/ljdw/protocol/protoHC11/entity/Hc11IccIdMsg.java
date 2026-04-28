package com.swd.ljdw.protocol.protoHC11.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Hc11IccIdMsg {
    /**
     * imei
     */
    private String imei;
    /**
     * iccid
     */
    private String iccId;
}
