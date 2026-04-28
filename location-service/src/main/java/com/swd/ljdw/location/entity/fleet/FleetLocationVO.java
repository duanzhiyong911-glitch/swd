package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetLocationVO {
    @ApiModelProperty("原始经度")
    private Double lon;
    @ApiModelProperty("原始纬度")
    private Double lat;
    @ApiModelProperty("校准经度")
    private Double lonc;
    @ApiModelProperty("校准纬度")
    private Double latc;
}
