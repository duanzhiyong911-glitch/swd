package com.swd.ljdw.user.entity.dto.req.employee;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2023/12/4
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("查询部门成员(分页)请求实体")
public class GetByDepartmentPageReqDto extends TimeRangePageDto {
    @ApiModelProperty("部门id")
    private Long deptId;
}
