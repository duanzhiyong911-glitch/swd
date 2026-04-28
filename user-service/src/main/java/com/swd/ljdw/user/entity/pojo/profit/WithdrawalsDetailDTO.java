package com.swd.ljdw.user.entity.pojo.profit;

import com.swd.ljdw.user.entity.pojo.user.ToClientSmsDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 提现明细表
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-07-20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "WithdrawalsDetailDTO", description = "提现明细表")
public class WithdrawalsDetailDTO extends ToClientSmsDto implements Serializable {

    /**
     * 收款账户(****0123（xx银行）或者180****01（支付宝）)
     */
    @ApiModelProperty(value = "收款账户(****0123（xx银行）或者180****01（支付宝）)",required = true)
    private String receivingAccount;

    /**
     * 收款人
     */
    @ApiModelProperty(value = "收款人",required = true)
    private String receiver;

    @ApiModelProperty(value = "银行名称（收款账户类型为银行卡时使用）")
    private String bankName;

    /**
     * 身份证号
     */
    @ApiModelProperty(value = "身份证号(个人提现用)")
    private String idCardNumber;

    @ApiModelProperty(value = "发票链接(企业提现用)")
    private String invoiceUrl;

    /**
     * 提现金额
     */
    @ApiModelProperty(value = "提现金额",required = true)
    private BigDecimal withdrawalsAmount;

    /**
     * 到账金额
     */
    @ApiModelProperty(value = "到账金额",required = true)
    private BigDecimal receivedAmount;

    /**
     * 扣除金额
     */
    @ApiModelProperty(value = "扣除金额",required = true)
    private BigDecimal deductionAmount;

    /**
     * 手续费
     */
    @ApiModelProperty(value = "手续费",required = true)
    private BigDecimal serviceCharge;


    /**
     * 类型（1企业账号，2个人账号）
     */
    @ApiModelProperty(value = "类型（1企业账号，2个人账号）",required = true)
    private Integer type;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id",required = true)
    private Long serviceProviderId;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种",required = true)
    private String currency;
    /**
     * 验证码
     */
    @ApiModelProperty(value = "验证码",required = true)
    private String verificationCode;

    /**
     * 提现类型
     */
    @ApiModelProperty(value = "提现类型（1为银行卡，2为支付宝，3为微信（暂不实现））",required = true)
    private Integer withdrawalType;

    /**
     * 费率(手续费率 1.企业1%(不固定) 2.个人9.8%)
     */
    @ApiModelProperty(value = "费率(手续费率 1.企业1%(不固定) 2.个人9.8%)")
    private BigDecimal chargeRate;

    /**
     * 补差额(税)=提现金额/(1+税率)*(6%-税率)*(1+12%) (仅企业提现)
     */
    @ApiModelProperty(value = "补差额(税)=提现金额/(1+税率)*(6%-税率)*(1+12%) (仅企业提现)")
    private BigDecimal taxDiff;

    /**
     * 税率(只有企业提现有)
     */
    @ApiModelProperty(value = "税率(只有企业提现有 单位%)")
    private BigDecimal taxRate;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注",required = false)
    private String remark;

    /**
     * 可用账户id
     */
    @ApiModelProperty(value = "可用账户id", hidden = true)
    private Long availableAccountId;

    /**
     * 冻结账户id
     */
    @ApiModelProperty(value = "冻结账户id", hidden = true)
    private Long frozenAccountId;

    @ApiModelProperty(value = "购买方名称")
    private String purchaserName;

    /**
     * 购买方税号
     */
    @ApiModelProperty(value = "购买方税号")
    private String purchaserTaxNumber;

    /**
     * 销售方名称
     */
    @ApiModelProperty(value = "销售方名称")
    private String sellerName;

    /**
     * 销售方税号
     */
    @ApiModelProperty(value = "销售方税号")
    private String sellerTaxNumber;

    @ApiModelProperty(value = "发票名称")
    private String invoiceName;


}
