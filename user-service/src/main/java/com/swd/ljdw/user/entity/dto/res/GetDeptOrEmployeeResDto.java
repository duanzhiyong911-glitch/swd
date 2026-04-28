package com.swd.ljdw.user.entity.dto.res;

import com.swd.ljdw.user.entity.dto.res.department.DeptBriefResDto;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/2/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("查询部门或成员响应实体")
public class GetDeptOrEmployeeResDto {
    @ApiModelProperty("部门列表")
    List<DeptBriefResDto> deptList;
    @ApiModelProperty("成员列表")
    List<EmployeeBriefResDto> employeeList;
}
