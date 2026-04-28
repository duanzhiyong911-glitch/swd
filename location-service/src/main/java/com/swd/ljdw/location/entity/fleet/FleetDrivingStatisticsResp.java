package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetDrivingStatisticsResp {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("总里程（米）")
    private Long allMileage;
    @ApiModelProperty("运动时长(秒)")
    private Long runTime;
    @ApiModelProperty("怠速时长（秒）")
    private Long idleTime;
    @ApiModelProperty("静止时长（秒）")
    private Long stillnessTime;
    @ApiModelProperty("设备名称")
    private String machineName;
}
