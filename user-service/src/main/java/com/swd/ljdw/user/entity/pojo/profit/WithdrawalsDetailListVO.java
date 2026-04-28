package com.swd.ljdw.user.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 提现明细VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalsDetailListVO implements Serializable {
    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 提现主键id
     */
    @ApiModelProperty(value = "提现主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private String id;

    @ApiModelProperty(value = "序号")
    private Integer no;

    @ApiModelProperty(value = "可用账户id")
    private String accountId;

    @ApiModelProperty(value = "B端用户id")
    private String bisUserId;

    @ApiModelProperty(value = "提现账户名")
    private String withdrawalsAccount;

    /**
     * 业务订单号
     */
    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

    /**
     * 收款账户(****0123（xx银行）或者180****01（支付宝）)
     */
    @ApiModelProperty(value = "收款账户(****0123（xx银行）或者180****01（支付宝）)")
    private String receivingAccount;

    /**
     * 收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）
     */
    @ApiModelProperty(value = "收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）")
    private Integer receivingAccountType;

    /**
     * 收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）
     */
    @ApiModelProperty(value = "收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）")
    private String receivingAccountTypeStr;

    /**
     * 收款人
     */
    @ApiModelProperty(value = "收款人")
    private String receiver;

    @ApiModelProperty(value = "银行名称（收款账户类型为银行卡时使用）")
    private String bankName;

    /**
     * 提现金额
     */
    @ApiModelProperty(value = "提现金额")
    private String withdrawalsAmount;

    @ApiModelProperty(value = "税率(只有企业提现有 单位%)")
    private String taxRate;

    @ApiModelProperty(value = "补差额(税)=提现金额/(1+税率)*(6%-税率)*(1+12%) (仅企业提现)")
    private String taxDiff;

    @ApiModelProperty(value = "费率(手续费率 1.企业1%(不固定) 2.个人9.8%)")
    private String chargeRate;

    @ApiModelProperty(value = "手续费")
    private String serviceCharge;

    @ApiModelProperty(value = "扣除金额")
    private String deductionAmount;

    @ApiModelProperty(value = "关联单号（云平台订单号）")
    private String withdrawalsOrderId;

    /**
     * 状态(0提现中，1提现成功，2提现失败，3退汇）
     */
    @ApiModelProperty(value = "状态(0提现中，1提现成功，2提现失败，3退汇）")
    private Integer status;

    /**
     * 状态(0提现中，1提现成功，2提现失败，3退汇）
     */
    @ApiModelProperty(value = "状态(0提现中，1提现成功，2提现失败，3退汇）")
    private String statusStr;

    /**
     * 类型（1企业账号，2个人账号）
     */
    @ApiModelProperty(value = "类型（1企业账号，2个人账号）")
    private Integer type;

    /**
     * 类型（1企业账号，2个人账号）
     */
    @ApiModelProperty(value = "类型（1企业账号，2个人账号）")
    private String typeStr;

    /**
     * 申请时间
     */
    @ApiModelProperty(value = "申请时间")
    private String applyTime;
}
