package com.swd.ljdw.api.pojo.user.department;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/6
 */
@Data
@ApiModel("获取部门id列表接口请求实体")
public class GetDeptIdListReqDto {
    @ApiModelProperty("部门id")
    private Long deptId;
    @ApiModelProperty("成员id")
    private Long employeeId;
}
