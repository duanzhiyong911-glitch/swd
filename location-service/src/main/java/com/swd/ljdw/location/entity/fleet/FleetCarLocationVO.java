package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetCarLocationVO {
    @ApiModelProperty("开始点")
    private FleetLocationVO startLocation;
    @ApiModelProperty("结束点")
    private FleetLocationVO endLocation;
}
