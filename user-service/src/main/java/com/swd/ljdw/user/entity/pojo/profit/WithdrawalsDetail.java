package com.swd.ljdw.user.entity.pojo.profit;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 提现明细表
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_withdrawals_detail")
public class WithdrawalsDetail implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 提现主键id
     */
    @TableId("id")
    private Long id;

    /**
     * 可用账号id
     */
    @TableField("account_id")
    private Long accountId;

    /**
     * 提现单号（云平台订单号）
     */
    @TableField("withdrawals_order_id")
    private String withdrawalsOrderId;

    /**
     * B端用户id
     */
    @TableField("bis_user_id")
    private Long bisUserId;

    /**
     * 收款账户(****0123（xx银行）或者180****01（支付宝）)
     */
    @TableField("receiving_account")
    private String receivingAccount;

    /**
     * 收款人
     */
    @TableField("receiver")
    private String receiver;

    @TableField("bank_name")
    private String bankName;

    /**
     * 提现金额
     */
    @TableField("withdrawals_amount")
    private BigDecimal withdrawalsAmount;

    /**
     * 到账金额(仅个人提现有)
     */
    @TableField("received_amount")
    private BigDecimal receivedAmount;

    /**
     * 扣除金额
     */
    @TableField("deduction_amount")
    private BigDecimal deductionAmount;

    /**
     * 手续费
     */
    @TableField("service_charge")
    private BigDecimal serviceCharge;

    /**
     * 税率(只有企业提现有 单位%)
     */
    @TableField("tax_rate")
    private BigDecimal taxRate;

    /**
     * 补差额(税)=提现金额/(1+税率)*(6%-税率)*(1+12%) (仅企业提现)
     */
    @TableField("tax_diff")
    private BigDecimal taxDiff;

    /**
     * 费率(手续费率 1.企业1%(不固定) 2.个人9.8%)
     */
    @TableField("charge_rate")
    private BigDecimal chargeRate;

    /**
     * 状态(0提现中，1提现成功，2提现失败，3退汇）
     */
    @TableField("status")
    private Integer status;

    /**
     * 类型（1企业账号，2个人账号）
     */
    @TableField("type")
    private Integer type;

    /**
     * 审核账号id（企业提现线下审核）
     */
    @TableField("review_account_id")
    private Long reviewAccountId;

    /**
     * 发票链接（企业提现用）
     */
    @TableField("invoice_url")
    private String invoiceUrl;

    /**
     * 申请时间
     */
    @TableField("apply_time")
    private Date applyTime;

    /**
     * 提现时间（打款时间）
     */
    @TableField("withdrawals_time")
    private Date withdrawalsTime;

    /**
     * 退汇时间
     */
    @TableField("return_remittance_time")
    private Date returnRemittanceTime;

    /**
     * 提现成功回单（状态为1提现成功使用）
     */
    @TableField("withdrawals_success_receipt_url")
    private String withdrawalsSuccessReceiptUrl;

    /**
     * 打款失败原因（状态为2提现失败使用）
     */
    @TableField("withdrawals_failure_reason")
    private String withdrawalsFailureReason;

    /**
     * 退汇原因（状态为3退汇使用）
     */
    @TableField("return_remittance_reason")
    private String returnRemittanceReason;

    /**
     * 打款失败备注
     */
    @TableField("remarks")
    private String remarks;

    /**
     * 审核状态（0.审核中，1.审核完成）
     */
    @TableField("review_type")
    private Integer reviewType;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @TableField("deleted")
    private Integer deleted;

    /**
     * 业务订单号
     */
    @TableField("bus_trade_no")
    private String busTradeNo;

    /**
     * 收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）
     */
    @TableField("receiving_account_type")
    private Integer receivingAccountType;




}
