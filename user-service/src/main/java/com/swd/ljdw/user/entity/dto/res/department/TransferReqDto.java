package com.swd.ljdw.user.entity.dto.res.department;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/12/1
 */
@Data
@ApiModel("转移部门请求实体")
public class TransferReqDto {
    @ApiModelProperty("新的父级部门id")
    private Long newParentId;
    @ApiModelProperty("需要转移的部门id")
    private Long deptId;
}
