package com.swd.ljdw.user.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 个人金融账号表（银行卡、支付宝）
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PersionalFinancialAccountDTO", description="个人金融账号表（银行卡、支付宝）")
public class PersionalFinancialAccountDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键id（新增不传，修改传）")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 个人账号id
     */
    @ApiModelProperty(value = "个人账号id", hidden = true)
    private String persionalAccountId;

    /**
     * 类型，1为银行卡，2为支付宝，3为微信（暂不实现）
     */
    @ApiModelProperty(value = "类型，1为银行卡，2为支付宝，3为微信（暂不实现）")
    private Integer type;

    /**
     * 账号信息（银行卡号，支付宝账号，微信账号）
     */
    @ApiModelProperty(value = "账号信息（银行卡号，支付宝账号，微信账号）")
    private String accountNumber;

    /**
     * 银行名称
     */
    @ApiModelProperty(value = "银行名称", hidden = true)
    private String bankName;

    /**
     * 银行卡图标url
     */
    @ApiModelProperty(value = "银行卡图标url", hidden = true)
    private String bankCardUrl;

    /**
     * 银行卡图标url
     */
    @ApiModelProperty(value = "银行卡图标链接（包含域名）", hidden = true)
    private String bankCardFullUrl;


    @ApiModelProperty(value = "是否默认支付（0.否，1.是）")
    private Integer isDefaultPayment;

}
