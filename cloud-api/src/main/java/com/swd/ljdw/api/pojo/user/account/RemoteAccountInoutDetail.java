package com.swd.ljdw.api.pojo.user.account;


import com.swd.ljdw.commons.util.DateTimeUtil;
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
public class RemoteAccountInoutDetail implements Serializable {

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

    private String busTradeNo;

    /**
     * 收入类型，0：收入，1：支出
     */
    private Integer inOutType;

    /**
     * 交易类型：可用账户：0 收入-分账；1 支出-提现 2：线下分账，3：线下提现 4 支出-提现手续费 5 收入-退汇 6 收入-手续费 7 支出-线下分账。
     * 冻结账户：10 收入-提现冻结 11 收入-提现手续费冻结 12 支出-提现到账解冻 13 支出-提现失败解冻 14 支出-提现到账手续费解冻  15 支出-提现失败手续费解冻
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

    public RemoteAccountInoutDetail(){}

    public RemoteAccountInoutDetail(Long id, Long accountId, Long payId, String accountName, Integer inOutType, Integer tradeType, BigDecimal amount, BigDecimal balance, String currency) {
        this.id = id;
        this.accountId = accountId;
        this.payId = payId;
        this.accountName = accountName;
        this.inOutType = inOutType;
        this.tradeType = tradeType;
        this.amount = amount;
        this.balance = balance;
        this.currency = currency;
        this.createTime = DateTimeUtil.getUTCDate();
        this.updateTime = DateTimeUtil.getUTCDate();
    }
}
