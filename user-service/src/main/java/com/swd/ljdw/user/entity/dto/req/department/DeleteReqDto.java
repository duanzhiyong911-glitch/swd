package com.swd.ljdw.user.entity.dto.req.department;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/30
 */
@Data
@ApiModel("删除部门请求实体")
public class DeleteReqDto {
    @ApiModelProperty(value = "部门id", required = true)
    private Long deptId;
}
