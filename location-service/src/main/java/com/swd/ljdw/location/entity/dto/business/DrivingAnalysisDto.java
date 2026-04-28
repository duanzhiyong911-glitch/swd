package com.swd.ljdw.location.entity.dto.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DrivingAnalysisDto {
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("开始时间")
    private String startTime;
    @ApiModelProperty("结束时间")
    private String endTime;
    @ApiModelProperty("地图类型")
    private Integer mapType;
    @ApiModelProperty
    private Long entId;
    @ApiModelProperty
    private Long groupId;

    private Integer pageSize = 20;
    /**页码*/
    private Integer pageIndex = 1;

}
