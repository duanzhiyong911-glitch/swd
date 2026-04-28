package com.swd.ljdw.user.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 提现明细详情VO
 */
@Data
public class WithdrawalsDetailVO {
    @ApiModelProperty(value = "提现主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "提现单号（业务订单号）")
    private String busTradeNo;

    @ApiModelProperty(value = "关联单号（云平台订单号）")
    private String withdrawalsOrderId;

    @ApiModelProperty(value = "收款账户(****0123（xx银行）或者180****01（支付宝）)")
    private String receivingAccount;

    @ApiModelProperty(value = "收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）")
    private Integer receivingAccountType;

    @ApiModelProperty(value = "收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）")
    private String receivingAccountTypeStr;

    @ApiModelProperty(value = "提现账户名")
    private String withdrawalsAccount;

    @ApiModelProperty(value = "收款人")
    private String receiver;

    @ApiModelProperty(value = "提现金额")
    private String withdrawalsAmount;

    @ApiModelProperty(value = "到账金额")
    private String receivedAmount;

    @ApiModelProperty(value = "扣除金额")
    private String deductionAmount;

    @ApiModelProperty(value = "手续费")
    private String serviceCharge;

    @ApiModelProperty(value = "税率")
    private String taxRate;

    @ApiModelProperty(value = "补差额(税)")
    private String taxDiff;

    @ApiModelProperty(value = "费率")
    private String chargeRate;

    @ApiModelProperty(value = "状态(0提现中，1提现成功，2提现失败，3退汇）")
    private Integer status;

    @ApiModelProperty(value = "状态(0提现中，1提现成功，2提现失败，3退汇）")
    private String statusStr;

    @ApiModelProperty(value = "类型（1企业账号，2个人账号）")
    private Integer type;

    @ApiModelProperty(value = "类型（1企业账号，2个人账号）")
    private String typeStr;

    @ApiModelProperty(value = "审核账号（企业提现线下审核）")
    private Long reviewAccountId;

    @ApiModelProperty(value = "审核账号名称（企业提现线下审核）")
    private String reviewAccountName;

    @ApiModelProperty(value = "发票链接(企业提现用)")
    private String invoiceUrl;

    @ApiModelProperty(value = "发票链接含域名(企业提现用)")
    private String invoiceFullUrl;

    @ApiModelProperty(value = "发票文件名称(企业提现用)")
    private String invoiceFileName;

    @ApiModelProperty(value = "申请时间")
    private String applyTime;

    @ApiModelProperty(value = "提现时间（打款时间）")
    private String withdrawalsTime;

    @ApiModelProperty(value = "退汇时间")
    private String returnRemittanceTime;

    @ApiModelProperty(value = "提现成功回单（状态为1提现成功使用）")
    private String withdrawalsSuccessReceiptUrl;

    @ApiModelProperty(value = "提现成功回单链接（状态为1提现成功使用）")
    private String withdrawalsSuccessReceiptFullUrl;

    @ApiModelProperty(value = "打款失败原因（状态为2提现失败使用）")
    private String withdrawalsFailureReason;

    @ApiModelProperty(value = "退汇原因（状态为3退汇使用）")
    private String returnRemittanceReason;

    @ApiModelProperty(value = "打款失败备注")
    private String remarks;
}
