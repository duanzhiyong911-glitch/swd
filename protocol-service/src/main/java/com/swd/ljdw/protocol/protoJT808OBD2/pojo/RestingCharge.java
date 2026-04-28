package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import lombok.Data;

@Data
public class RestingCharge {
    /**
     * 电池百分比
     */
    private Integer percentageOfBattery;

    /**
     * 时间
     */
    private String time;
}
