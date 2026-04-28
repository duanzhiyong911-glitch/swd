package com.swd.ljdw.location.entity.dto.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class StatistDriveSpanReq {
    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    @ApiModelProperty(value = "时间区间")
    private String timeSpans;

    @ApiModelProperty(value = "间隔")
    private Long intervalTime;


    // Long carId, String timeSpans, Long intervalTime

}
