package com.swd.ljdw.location.entity.fleet;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class FleetHistoryPositionReq {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("请求时间")
    private String requestTime;
    @ApiModelProperty(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = true)
    private Integer mapType;
}
