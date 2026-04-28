package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "断开油电指令")
public class RemoteControlPoilVo {
    @ApiModelProperty(value = "设备IMEI")
    private String imei;
    @ApiModelProperty(value = "设备SIM卡号")
    private String simNo;
    @ApiModelProperty(value = "开关状态（0:关 1:开）")
    private Integer on;
    @ApiModelProperty(value = "token, 仅用于对外api")
    private String token;
}
