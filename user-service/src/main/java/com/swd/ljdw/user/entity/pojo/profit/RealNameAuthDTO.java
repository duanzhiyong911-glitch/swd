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
 * 实名认证表
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="RealNameAuthDTO", description="实名认证表")
public class RealNameAuthDTO extends ToClientSmsDto implements Serializable{

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    @ApiModelProperty(value = "B端用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /**
     * 营业执照路径
     */
    @ApiModelProperty(value = "营业执照路径")
    private String businessLicenseUrl;

    @ApiModelProperty(value = "营业执照链接")
    private String businessLicenseFullUrl;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String businessName;

    /**
     * 统一社会信用代码
     */
    @ApiModelProperty(value = "统一社会信用代码")
    private String creditCode;

    /**
     * 法定代表人姓名
     */
    @ApiModelProperty(value = "法定代表人姓名")
    private String legalRepresentative;

    /**
     * 身份证-人像面照片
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


    @ApiModelProperty(value = "验证码")
    private String verificationCode;

    @ApiModelProperty(value = "类型 0.个人认证 1.企业认证")
    private Integer type;

    @ApiModelProperty(value = "认证状态 0.未认证 1.认证中 2.已认证 3.认证失败", hidden = true)
    private Integer status;

}
