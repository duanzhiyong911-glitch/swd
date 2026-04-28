package com.swd.ljdw.location.entity.dto.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DistanceStaStatisticsVo {

    @ApiModelProperty("行驶次数")
    private Long runCount;

    @ApiModelProperty("行驶总里程")
    private Double totalMileage;

    @ApiModelProperty("行驶总时长")
    private Long runTime;

}
