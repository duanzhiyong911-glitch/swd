package com.swd.ljdw.function.pack.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * 订单相关的表单合计金额
 * @author LiuYadai 2023年1月30日15:43:46
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value="OrderSumAmountDTO", description="")
public class OrderSumAmountDTO {

    @ApiModelProperty(value = "合计金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "币种")
    private String currency;

}
