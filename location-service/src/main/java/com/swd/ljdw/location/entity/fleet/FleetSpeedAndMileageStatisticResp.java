package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class FleetSpeedAndMileageStatisticResp {
    @ApiModelProperty("统计类型（0：0-40，1：40-60，2：60-80，3：80+）")
    private Integer type;
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("里程")
    private Double mileage;
}
