package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MileageStatisticsVO {
    @ApiModelProperty("统计时间")
    private String statisticsTime;
    @ApiModelProperty("里程（米）")
    private Integer mileage;
}
