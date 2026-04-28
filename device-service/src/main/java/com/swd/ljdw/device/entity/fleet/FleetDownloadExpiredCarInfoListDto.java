package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetDownloadExpiredCarInfoListDto {
    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("imei")
    private String imei;

    @ApiModelProperty("machineTypeId")
    private Integer machineType;

    @ApiModelProperty("过期时间")
    private String serviceTime;

    @ApiModelProperty("已过期（天）")
    private int serviceDay;

    @ApiModelProperty("归属组织")
    private String entName;

    @ApiModelProperty("归属组织id")
    private Long entId;
}
