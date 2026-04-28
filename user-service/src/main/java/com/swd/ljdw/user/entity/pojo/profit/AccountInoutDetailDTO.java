package com.swd.ljdw.user.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 数据对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="AccountInoutDetailDTO", description="")
public class AccountInoutDetailDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，收支明细id
     */
    @ApiModelProperty(value = "主键，收支明细id")
    private Long id;

    /**
     * 账户id
     */
    @ApiModelProperty(value = "账户id")
    private Long accountId;

    /**
     * 账户名称
     */
    @ApiModelProperty(value = "账户名称")
    private String accountName;

    /**
     * 业务订单号
     */
    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

    /**
     * 收入类型，0：收入，1：支出
     */
    @ApiModelProperty(value = "收入类型，0：收入，1：支出")
    private Integer inOutType;

    /**
     * 交易类型，0：分账，1：提现
     */
    @ApiModelProperty(value = "交易类型，0：分账，1：提现")
    private Integer tradeType;

    /**
     * 收支金额
     */
    @ApiModelProperty(value = "收支金额")
    private BigDecimal amount;

    /**
     * 账号余额
     */
    @ApiModelProperty(value = "账号余额")
    private BigDecimal balance;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;




}
