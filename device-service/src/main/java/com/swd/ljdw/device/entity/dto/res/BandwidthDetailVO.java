package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量明细")
public class BandwidthDetailVO {

    @ApiModelProperty("日期")
    private String statDate;

    @ApiModelProperty("明细类型，1:充值 2:回收 3:消耗")
    private Integer detailType;

    @ApiModelProperty("流量大小")
    private String dataSize;
} 