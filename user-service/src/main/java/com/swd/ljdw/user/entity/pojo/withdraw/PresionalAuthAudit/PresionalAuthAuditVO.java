package com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 个人实名审核VO
 * @Author: ZhangQin
 * @Date:   2023-10-10
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PresionalAuthAuditVO", description="个人实名审核VO")
public class PresionalAuthAuditVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    @ApiModelProperty(value = "审核单号")
    private String auditNumber;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "法定代表人身份证号码")
    private String idcardNumber;

    @ApiModelProperty(value = "手机号码")
    private String phoneNumber;

    @ApiModelProperty(value = "身份证-正面路径")
    private String idcardFrontUrl;

    @ApiModelProperty(value = "身份证-正面链接")
    private String idcardFrontFullUrl;

    @ApiModelProperty(value = "身份证-反面路径")
    private String idcardBackUrl;

    @ApiModelProperty(value = "身份证-反面链接")
    private String idcardBackFullUrl;

    @ApiModelProperty(value = "申请人用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long applyUserId;

    @ApiModelProperty(value = "申请人 名称+登录账号")
    private String applyUserName;

    @ApiModelProperty(value = "审核人用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long auditUserId;

    @ApiModelProperty(value = "审核人 名称 +登录账号")
    private String auditUserName;

    @ApiModelProperty(value = "审核状态，0：审核中，1：审核通过，2：审核不通过")
    private Integer status;

    @ApiModelProperty(value = "审核状态，0：审核中，1：审核通过，2：审核不通过")
    private String statusStr;

    @ApiModelProperty(value = "审核结果，0：同意，1：不同意")
    private Integer auditResult;

    @ApiModelProperty(value = "审核结果，0：同意，1：不同意")
    private String auditResultStr;

    @ApiModelProperty(value = "审核意见")
    private String reviewComments;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
