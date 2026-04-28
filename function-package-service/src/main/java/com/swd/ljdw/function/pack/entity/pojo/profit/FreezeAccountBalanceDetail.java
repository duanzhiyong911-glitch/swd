package com.swd.ljdw.function.pack.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 冻结余额组成明细
 * @author Zhangqin
 * @date 2023/10/11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="FreezeAccountBalanceDetail", description="冻结余额组成明细")
public class FreezeAccountBalanceDetail implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 冻结分账金额
     */
    @ApiModelProperty(value = "冻结分账金额")
    private BigDecimal profitFreezeBalance;
    /**
     * 冻结分账金额字符串
     */
    @ApiModelProperty(value = "冻结分账金额字符串")
    private String profitFreezeBalanceStr;
    /**
     * 冻结提现金额
     */
    @ApiModelProperty(value = "冻结提现金额")
    private BigDecimal withdrawalsFreezeBalance;
    /**
     * 冻结提现金额字符串
     */
    @ApiModelProperty(value = "冻结提现金额字符串")
    private String withdrawalsFreezeBalanceStr;

}
