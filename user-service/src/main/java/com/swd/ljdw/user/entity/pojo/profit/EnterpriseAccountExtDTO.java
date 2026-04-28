package com.swd.ljdw.user.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.user.entity.pojo.user.ToClientSmsDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 账户扩展信息企业账号
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="EnterpriseAccountExtDTO", description="账户扩展信息企业账号")
public class EnterpriseAccountExtDTO extends ToClientSmsDto implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 企业账户扩展信息id
     */
    @ApiModelProperty(value = "企业账户扩展信息id（新增不传，更新传）")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    /**
     * B端用户id
     */
    @ApiModelProperty(value = "B端用户id",hidden = true)
    private Long bisUserId;

    /**
     * 开户许可证路径
     */
    @ApiModelProperty(value = "开户许可证路径")
    private String accountOpeningPermitUrl;

    @ApiModelProperty(value = "开户许可证链接")
    private String accountOpeningPermitFullUrl;

    /**
     * 提现账户名
     */
    @ApiModelProperty(value = "提现账户名")
    private String withdrawalAccountName;

    /**
     * 开户行
     */
    @ApiModelProperty(value = "开户行")
    private String bankName;

    /**
     * 收款账户
     */
    @ApiModelProperty(value = "收款账户")
    private String receivingAccount;

    /**
     * 购买方名称
     */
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

    @ApiModelProperty(value = "验证码")
    private String verificationCode;
}
