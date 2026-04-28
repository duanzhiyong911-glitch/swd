package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetMileageAnalysisReq {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = true)
    private Integer mapType;
}
