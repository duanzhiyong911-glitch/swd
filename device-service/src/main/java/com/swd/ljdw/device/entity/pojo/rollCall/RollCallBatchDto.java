package com.swd.ljdw.device.entity.pojo.rollCall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-点名指令批量下发")
public class RollCallBatchDto {
    @ApiModelProperty("组织ID")
    private Long entId;
    @ApiModelProperty("imei")
    private List<String> imeis;
}
