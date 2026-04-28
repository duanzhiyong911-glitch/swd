package com.swd.ljdw.function.pack.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetOrderAccount {

    @ApiModelProperty(value = "总额")
    private BigDecimal amount;
}
