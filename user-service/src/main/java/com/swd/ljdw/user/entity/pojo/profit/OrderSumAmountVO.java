package com.swd.ljdw.user.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 订单相关的表单合计金额
 * @author LiuYadai 2023年1月30日15:43:46
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value="OrderSumAmountVO展示对象", description="表单合计金额")
public class OrderSumAmountVO {

    @ApiModelProperty(value = "合计金额（带币种符号）")
    private String amount;

    @ApiModelProperty(value = "类型 1.收支金额 2.冻结金额 3.已到账金额")
    private Integer type;

    @ApiModelProperty(value = "币种")
    private String currency;

}
