package com.swd.ljdw.user.entity.dto.req.department;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2023/11/30
 */
@Data
@ApiModel("新增部门请求实体")
@NoArgsConstructor
@AllArgsConstructor
public class CreateReqDto {
    @ApiModelProperty("父级部门id")
    private Long parentId;
    @ApiModelProperty(value = "部门名称", required = true)
    private String deptName;
}
