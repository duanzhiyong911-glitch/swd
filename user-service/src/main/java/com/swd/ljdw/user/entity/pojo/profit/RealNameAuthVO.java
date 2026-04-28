package com.swd.ljdw.user.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(description = "实名认证信息")
public class RealNameAuthVO{

    /**
     * 营业执照路径
     */
    @ApiModelProperty(value = "营业执照路径")
    private String businessLicenseUrl;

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
     * 身份证-正面路径
     */
    @ApiModelProperty(value = "身份证-正面路径")
    private String idcardFrontUrl;

    /**
     * 身份证-反面路径
     */
    @ApiModelProperty(value = "身份证-反面路径")
    private String idcardBackUrl;

    /**
     * 法定代表人身份证号码
     */
    @ApiModelProperty(value = "法定代表人身份证号码")
    private String idcardNumber;

    /**
     * 手机号码
     */
    @ApiModelProperty(value = "手机号码")
    private String phoneNumber;

    @ApiModelProperty(value = "类型 0.个人认证 1.企业认证")
    private Integer type;

    @ApiModelProperty(value = "认证状态 0.未认证 1.认证中 2.已认证 3.认证失败", hidden = true)
    private Integer status;
}

