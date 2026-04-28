package com.swd.ljdw.user.entity.dto.res.employee;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.user.entity.dto.res.department.BriefResDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/2/26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("成员详情响应实体")
public class EmployeeInfoResDto extends EmployeeBriefResDto{
    @ApiModelProperty("部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;
    @ApiModelProperty("部门名称")
    private String deptName;

    public EmployeeInfoResDto(EmployeeBriefResDto employeeResDto, BriefResDto department) {
        this.setEmployeeId(employeeResDto.getEmployeeId());
        this.setNickName(employeeResDto.getNickName());
        this.setRoleName(employeeResDto.getRoleName());
        this.setUserName(employeeResDto.getUserName());
        this.setCreateTime(employeeResDto.getCreateTime());
        this.deptId = department.getDeptId();
        this.deptName = department.getDeptName();
    }
}
