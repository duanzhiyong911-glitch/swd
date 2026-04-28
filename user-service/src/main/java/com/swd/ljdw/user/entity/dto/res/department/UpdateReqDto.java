package com.swd.ljdw.user.entity.dto.res.department;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/12/1
 */
@Data
@ApiModel("更新部门信息")
public class UpdateReqDto {
    @ApiModelProperty(value = "部门id", required = true)
    private Long deptId;
    @ApiModelProperty("部门名称")
    private String deptName;
}
