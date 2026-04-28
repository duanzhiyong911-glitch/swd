package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarUpgradeDetailVO {
    @ApiModelProperty(value = "设备名称")
    private String machineName;
    @ApiModelProperty(value = "设备类型")
    private String equipmentType;
    @ApiModelProperty(value = "imei")
    private String imei;
}
