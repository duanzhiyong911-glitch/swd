package com.swd.ljdw.user.entity.pojo.withdraw.PresionalAuthAudit;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @Description: 个人实名审核分页查询请求参数
 * @Author: ZhangQin
 * @Date:   2023-10-10
 * @Version: V1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PresionalAuthAuditReq", description="个人实名审核分页查询请求参数")
public class PresionalAuthAuditReq extends TimeRangePageDto implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "服务商id")
    private Long serviceProviderId;

    @ApiModelProperty(value = "审核单号")
    private String auditNumber;

    @ApiModelProperty(value = "申请人用户id")
    private Long applyUserId;

    @ApiModelProperty(value = "审核状态，0：审核中，1：审核通过，2：审核不通过")
    private Integer status;
}
