package com.swd.ljdw.function.pack.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhangqin
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "服务商管理累计分账、余额总计VO")
public class AccruingAmountAndBalanceVO implements Serializable {
    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "累计分账")
    private BigDecimal accruingAmount;

    @ApiModelProperty(value = "累计分账(字符串)")
    private String accruingAmountStr;

    @ApiModelProperty(value = "余额总计")
    private BigDecimal totalBalance;

    @ApiModelProperty(value = "余额总计(字符串)")
    private String totalBalanceStr;
}
