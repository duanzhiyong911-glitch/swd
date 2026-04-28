package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("带宽充值/回收流量")
public class BandwidthRechargeDto {

    @ApiModelProperty("类型:1:充值 2:回收")
    private Integer rechargeType;

    @ApiModelProperty(value = "充值/回收明细",required = true)
    private List<BandwidthRecharge> bandwidthRecharge;

} 