package com.swd.ljdw.function.pack.entity.pojo.profit;


import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AccountInoutDetail implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，收支明细id
     */
    private Long id;

    /**
     * 账户id
     */
    private Long accountId;

    /**
     * 支付id
     */
    private Long payId;


    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 收入类型，0：收入，1：支出
     */
    private Integer inOutType;

    /**
     * 交易类型，0：分账，1：提现
     */
    private Integer tradeType;

    /**
     * 收支金额
     */
    private BigDecimal amount;

    /**
     * 账号余额
     */
    private BigDecimal balance;

    /**
     * 币种
     */
    private String currency;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

}
