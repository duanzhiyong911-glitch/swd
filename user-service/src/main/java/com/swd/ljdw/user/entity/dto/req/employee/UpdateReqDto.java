package com.swd.ljdw.user.entity.dto.req.employee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/12/4
 */
@Data
@ApiModel("更新成员请求实体")
public class UpdateReqDto {
    @ApiModelProperty("成员id")
    private Long employeeId;
    @ApiModelProperty("姓名")
    private String nickName;
    @ApiModelProperty("部门id")
    private Long deptId;
    @ApiModelProperty("角色id")
    private Long roleId;
}
