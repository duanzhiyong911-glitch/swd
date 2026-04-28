package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2022/9/14
 */
@Data
@AllArgsConstructor
public class VerReportMsg {
    private String imei;
    private String ver;
    private String verDate;
    private Integer cpuId;
    private String gsmType;
    private String gsmImei;
    private String simImsi;
    private String simIccid;
    private Integer carType;
    private String vin;
    private Long accumulatedTotalMileage;
    private Long cumulativeTotalFuelConsumption;
}
