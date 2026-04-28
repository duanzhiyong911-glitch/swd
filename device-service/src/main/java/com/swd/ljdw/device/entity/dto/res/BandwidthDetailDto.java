package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量明细分页请求")
public class BandwidthDetailDto {

    @ApiModelProperty(value = "设备id",required = true)
    private Long carId;

    @ApiModelProperty(value = "统计时间，格式：yyyy-MM",required = true)
    private String statMonth;

} 