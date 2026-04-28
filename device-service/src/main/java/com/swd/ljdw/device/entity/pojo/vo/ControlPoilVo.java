package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "断开油电指令")
public class ControlPoilVo {
    @ApiModelProperty(value = "设备IMEI")
    private String imei;
    @ApiModelProperty(value = "设备SIM卡号")
    private String simNo;
    @ApiModelProperty(value = "开关状态（0:关 1:开）")
    private Integer on;
}
