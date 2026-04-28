package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽充值/回收流量明细")
public class BandwidthRecharge {

    @ApiModelProperty(value = "设备id",required = true)
    private Long carId;

    @ApiModelProperty("IMEI")
    private String imei;

    @ApiModelProperty(value = "充值/回收流量大小,单位（G）",required = true)
    private Double dataSize;

} 