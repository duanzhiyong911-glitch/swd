package com.swd.ljdw.api.pojo.location.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author xJh
 * @date 2025/12/10
 **/
@Data
@Accessors(chain = true)
public class DistanceStaStatisticsV2Vo {

    @ApiModelProperty("行驶次数")
    private Integer runCount;

    @ApiModelProperty("停车次数")
    private Integer stopCount;

    @ApiModelProperty("行驶总里程")
    private Integer totalMileage;

    @ApiModelProperty("行驶总时长")
    private Long runTime;

    @ApiModelProperty("停车总时长")
    private Long stopTime;

}
