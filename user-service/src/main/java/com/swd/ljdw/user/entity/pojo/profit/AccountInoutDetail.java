package com.swd.ljdw.user.entity.pojo.profit;


import com.baomidou.mybatisplus.annotation.*;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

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
@TableName("t_account_inout_detail")
public class AccountInoutDetail implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，收支明细id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账户id
     */

    @TableField("account_id")
    private Long accountId;

    /**
     * 账户名称
     */
    @TableField("account_name")
    private String accountName;

    /**
     * 业务订单号
     */
    @TableField("bus_trade_no")
    private String busTradeNo;

    /**
     * 收入类型，0：收入，1：支出
     */
    @TableField("in_out_type")
    private Integer inOutType;

    /**
     * 交易类型：可用账户：0 收入-分账；1 支出-提现 2：线下分账，3：线下提现 4 支出-提现手续费 5 收入-退汇 6 收入-手续费 7 支出-线下分账。
     * 冻结账户：10 收入-提现冻结 11 收入-提现手续费冻结 12 支出-提现到账解冻 13 支出-提现失败解冻 14 支出-提现到账手续费解冻  15 支出-提现失败手续费解冻
     */
    @TableField("trade_type")
    private Integer tradeType;

    /**
     * 收支金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 账号余额
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 币种
     */
    @TableField("currency")
    private String currency;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    public AccountInoutDetail(){}

    public AccountInoutDetail(Long accountId, String accountName, String busTradeNo, Integer inOutType, Integer tradeType, BigDecimal amount, BigDecimal balance, String currency) {
        this.accountId = accountId;
        this.accountName = accountName;
        this.busTradeNo = busTradeNo;
        this.inOutType = inOutType;
        this.tradeType = tradeType;
        this.amount = amount;
        this.balance = balance;
        this.currency = currency;
    }
}
