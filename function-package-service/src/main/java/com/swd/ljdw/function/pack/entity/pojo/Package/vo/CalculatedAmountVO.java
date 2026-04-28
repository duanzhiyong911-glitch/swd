package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CalculatedAmountVO {
    @ApiModelProperty(value = "金额")
    private String amount;
}
