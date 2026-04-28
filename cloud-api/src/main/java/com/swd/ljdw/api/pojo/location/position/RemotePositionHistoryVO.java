package com.swd.ljdw.api.pojo.location.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemotePositionHistoryVO {

    @ApiModelProperty(value = "车辆编号", example = "123456", required = true)
    private Long carId;

    @ApiModelProperty(value = "开始时间", example = "2022-01-01 00:00:00", required = true)
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "2022-01-01 23:59:59", required = true)
    private String endTime;

    @ApiModelProperty(value = "地图编号", example = "1", required = false)
    private Integer mapType;

    @ApiModelProperty(value = "是否过滤轨迹漂移", example = "true", required = false)
    private Boolean filter;

    @ApiModelProperty(value = "时间间隔为秒", example = "60", required = false)
    private Long interval;

    @ApiModelProperty(value = "定位类型：0：卫星定位，1：卫星定位+LBS，2：卫星定位+LBS+WIFI", example = "0", required = false)
    private Integer pointType;

    @ApiModelProperty(value = "起点", example = "50", required = false)
    private String threshold;

}
