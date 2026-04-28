package com.swd.ljdw.user.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lrk
 * @date 2025/6/20
 */
@Data
public class SupervisorQueryDto {

    @ApiModelProperty("监管员名称")
    private String supervisorNickName;

    @ApiModelProperty("部门ID")
    private Long deptId;

    @ApiModelProperty("监管员成员ID")
    private Long supervisorEmpId;

}
