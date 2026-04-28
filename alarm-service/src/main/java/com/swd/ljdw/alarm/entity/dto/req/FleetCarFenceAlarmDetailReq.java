package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetCarFenceAlarmDetailReq {
    @ApiModelProperty(value = "设备id")
    private Long carId;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
    @ApiModelProperty(value = "数量", example = "20")
    private Integer pageSize = 20;
    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageIndex = 1;
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;
}
