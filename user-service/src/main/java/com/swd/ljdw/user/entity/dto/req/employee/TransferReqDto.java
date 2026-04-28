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
@ApiModel("调整成员所在部门请求实体")
public class TransferReqDto {
    @ApiModelProperty("成员id列表")
    private List<Long> employeeIdList;
    @ApiModelProperty("部门主键")
    private Long deptId;
}
