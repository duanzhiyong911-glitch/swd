package com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @Description: 个人实名审核编辑请求参数
 * @Author: ZhangQin
 * @Date:   2023-10-10
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PresionalAuthAuditEditReq", description="个人实名审核编辑请求参数")
public class PresionalAuthAuditEditReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty(value = "服务商id")
    private Long serviceProviderId;

    @ApiModelProperty(value = "审核结果，0：同意，1：不同意")
    private Integer auditResult;

    @ApiModelProperty(value = "审核意见")
    private String reviewComments;
}
