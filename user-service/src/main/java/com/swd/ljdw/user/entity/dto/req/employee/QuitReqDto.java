package com.swd.ljdw.user.entity.dto.req.employee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/12/4
 */
@Data
@ApiModel("成员移出部门请求实体")
public class QuitReqDto {
    @ApiModelProperty("成员id列表")
    private List<Long> employeeIdList;
    @ApiModelProperty("部门主键")
    private Long deptId;
}
