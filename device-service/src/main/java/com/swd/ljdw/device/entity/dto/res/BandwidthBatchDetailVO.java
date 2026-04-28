package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量批次详情")
public class BandwidthBatchDetailVO {

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("IMEI")
    private String imei;

    @ApiModelProperty("所属客户")
    private String enterpriseName;

    @ApiModelProperty("明细类型，1:充值 2:回收 3:消耗 ")
    private Integer detailType;

    @ApiModelProperty("Pro版流量大小（B）")
    private Long proDataSize;

    @ApiModelProperty("流量大小")
    private String dataSize;

} 