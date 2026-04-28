package com.swd.ljdw.api.pojo.user.supervisor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/6/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteSupervisorQueryDto {

    @ApiModelProperty("监管员名称")
    private String supervisorNickName;

    @ApiModelProperty("部门ID")
    private Long deptId;

    @ApiModelProperty("企业ID")
    private Long entId;

    @ApiModelProperty("监管员成员ID")
    private Long supervisorEmpId;

}
