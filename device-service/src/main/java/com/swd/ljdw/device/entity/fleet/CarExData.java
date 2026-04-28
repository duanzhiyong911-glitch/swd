package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarExData {
    @ApiModelProperty("空调:0：关, 1：开")
    private Integer acStatus;
    @ApiModelProperty("信号强度:0:弱，1:中，2:强")
    private Integer networkStrength;
    @ApiModelProperty("电源：0：无电压，1有电压")
    private Integer voltageStatus;
}
