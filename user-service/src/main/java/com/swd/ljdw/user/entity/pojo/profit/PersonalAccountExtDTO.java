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
import java.util.List;


/**
 * 账号信息扩展个人账号
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PersonalAccountExtDTO", description="账号信息扩展个人账号")
public class PersonalAccountExtDTO extends ToClientSmsDto implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 个人账户扩展信息id
     */
    @ApiModelProperty(value = "个人账户扩展信息id（新增不传，修改传）")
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
    @ApiModelProperty(value = "B端用户id", hidden = true)
    private Long bisUserId;

    /**
     * 收款人
     */
    @ApiModelProperty(value = "收款人")
    private String receiver;

    /**
     * 身份证-正面路径
     */
    @ApiModelProperty(value = "身份证-正面路径")
    private String idcardFrontUrl;

    @ApiModelProperty(value = "身份证-正面链接")
    private String idcardFrontFullUrl;


    /**
     * 身份证-反面路径
     */
    @ApiModelProperty(value = "身份证-反面路径")
    private String idcardBackUrl;

    @ApiModelProperty(value = "身份证-反面链接")
    private String idcardBackFullUrl;


    /**
     * 法定代表人身份证号码
     */
    @ApiModelProperty(value = "法定代表人身份证号码")
    private String idcardNumber;

    @ApiModelProperty(value = "个人金融账号表传参（银行卡、支付宝）")
    private List<PersionalFinancialAccountDTO> financialAccountDTOList;

    @ApiModelProperty(value = "验证码")
    private String verificationCode;
}
