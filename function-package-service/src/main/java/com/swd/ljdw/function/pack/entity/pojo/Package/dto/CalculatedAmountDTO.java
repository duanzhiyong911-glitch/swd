package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CalculatedAmountDTO {
    @ApiModelProperty(value = "设备id", required = true)
    private String deviceIds;
    @ApiModelProperty(value = "用户id", required = true)
    private Long userId;
    @ApiModelProperty(value = "套餐id", required = true)
    private Long packId;
}
