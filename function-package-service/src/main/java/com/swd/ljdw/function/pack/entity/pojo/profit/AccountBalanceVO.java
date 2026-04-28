package com.swd.ljdw.function.pack.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 账号信息表
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="AccountBalanceVO展示对象", description="账号余额")
public class AccountBalanceVO implements Serializable {

    /**
    * 序列化版本 UID.
    */
    private static final long serialVersionUID=1L;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    private Long serviceProviderId;
    /**
     * 账号金额
     */
    @ApiModelProperty(value = "账号金额")
    private BigDecimal balance;
    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;

}
