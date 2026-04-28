package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetMileageAnalysisResp {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("今日里程（米）")
    private Integer todayMileages;
    @ApiModelProperty("总里程（米）")
    private Integer totalMileages;
    @ApiModelProperty("当前行驶里程（米）")
    private Integer currentMileages;
    @ApiModelProperty("总持续时间（秒）")
    private Long allDuration;
    @ApiModelProperty("当前启动持续时间（秒）")
    private Long currentDuration;
}
