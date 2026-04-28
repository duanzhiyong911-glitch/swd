package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量充值添加设备返回")
public class BandwidthRechargeQueryVO {

    @ApiModelProperty("设备id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("IMEI")
    private String imei;

    @ApiModelProperty("所属客户")
    private String enterpriseName;

    @ApiModelProperty("剩余带宽流量(B)")
    private Long restOfDataBin;

    @ApiModelProperty("剩余带宽流量")
    private String restOfData;
} 