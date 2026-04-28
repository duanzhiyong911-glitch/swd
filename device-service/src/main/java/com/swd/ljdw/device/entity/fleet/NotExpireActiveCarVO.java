package com.swd.ljdw.device.entity.fleet;


import lombok.Data;

import java.util.Date;

@Data
public class NotExpireActiveCarVO {
    private Long carId;
    private String imei;
    private Integer serviceState;
    private String machineName;
    private Integer machineType;
    private Double fuelConsumption;
    private Date activeTime;
    private Integer carType;
}
