package com.swd.ljdw.device.entity.heavyDuty;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class HeavyDutyPageReq {
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    @ApiModelProperty(value = "carId")
    private Long carId;
    @ApiModelProperty(value = "地图编号", example = "1", required = false)
    private Integer mapType;
    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;
}
