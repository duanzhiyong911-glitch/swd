package com.swd.ljdw.device.entity.pojo.rollCall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-点名指令失败详单")
public class RollCallBathFailVo {
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("失败原因")
    private String reason;
}
