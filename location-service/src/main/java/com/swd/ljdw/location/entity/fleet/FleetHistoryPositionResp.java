package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetHistoryPositionResp {
    @ApiModelProperty("定位时间")
    private String positionTime;
    @ApiModelProperty("速度")
    private Integer speed;
    @ApiModelProperty("acc状态0关闭，1开启")
    private Integer accStatus;
    @ApiModelProperty("原始经度")
    private Double lon;
    @ApiModelProperty("原始纬度")
    private Double lat;
    @ApiModelProperty("校准经度")
    private Double lonc;
    @ApiModelProperty("校准纬度")
    private Double latc;
}
