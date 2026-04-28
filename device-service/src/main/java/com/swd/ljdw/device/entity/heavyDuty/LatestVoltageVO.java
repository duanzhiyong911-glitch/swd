package com.swd.ljdw.device.entity.heavyDuty;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LatestVoltageVO {
    @ApiModelProperty(value = "电压（mV）")
    private Double heavyDutyVoltage;
}
