package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.api.pojo.general.BaseDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarUpgradeDetailDto extends BaseDto {
    @ApiModelProperty(value = "升级批次id", required = true, dataType = "Long")
    private Long upgradeId;
    @ApiModelProperty(value = "设备名称", required = false, dataType = "String")
    private String machineName;
    @ApiModelProperty(value = "设备类型", required = false, dataType = "String")
    private String equipmentType;
    @ApiModelProperty(value = "imei", required = false, dataType = "String")
    private String imei;

    private Integer index;

    private Integer count;
}
