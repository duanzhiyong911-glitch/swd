package com.swd.ljdw.general.entity.api.heavyDuty;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HeavyDutyPageVO {
    @ApiModelProperty(value = "载重（t）")
    private Double heavyDuty;
    @ApiModelProperty(value = "速度")
    private BigDecimal speed;
    @ApiModelProperty(value = "时间")
    private String pointDt;
    @ApiModelProperty(value = "经度")
    private Double lon;
    @ApiModelProperty(value = "纬度")
    private Double lat;
    @ApiModelProperty(value = "校准经度")
    private Double lonc;
    @ApiModelProperty(value = "校准纬度")
    private Double latc;
}
