package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetTrackSharingReq {
    @ApiModelProperty(value = "车辆编号", example = "123456", required = true)
    private Long carId;
    @ApiModelProperty(value = "地图编号", example = "1", required = false)
    private Integer mapType;
    @ApiModelProperty(value = "开始时间", example = "2022-01-01 00:00:00", required = true)
    private String startTime;
    @ApiModelProperty(value = "结束时间", example = "2022-01-01 23:59:59", required = true)
    private String endTime;
    @ApiModelProperty(value = "定位类型：0：卫星定位，1：卫星定位+LBS，2：卫星定位+LBS+WIFI", example = "0", required = false)
    private Integer pointType;
    @ApiModelProperty("导出类型：1.excel 2.pdf")
    private Integer exportType;
    @ApiModelProperty(value = "时间间隔")
    private Long interval;

}
