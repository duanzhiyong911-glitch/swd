package com.swd.ljdw.device.entity.po;

import lombok.Data;

@Data
public class CarUpgradeDetail {
    private Long id;
    private Long upgradeId;
    private String  imei;
    private Integer machineTypeId;
    private String machineTypeName;
    private String machineName;
    private String createTime;
    private String updateTime;


}
