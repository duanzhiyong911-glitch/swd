package com.swd.ljdw.user.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.user.entity.dto.res.employee.EmployeeBriefResDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 监管员查询结果
 *
 * @author lrk
 * @date 2025/6/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorResDto {

    @ApiModelProperty("监管员成员ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long supervisorEmpId;

    @ApiModelProperty("监管员名称")
    private String supervisorNickName;

    @ApiModelProperty("监管员账号")
    private String supervisorUserName;

    public static SupervisorResDto convert(EmployeeBriefResDto employeeBriefResDto) {
        return SupervisorResDto.builder()
                .supervisorEmpId(employeeBriefResDto.getEmployeeId())
                .supervisorNickName(employeeBriefResDto.getNickName())
                .supervisorUserName(employeeBriefResDto.getUserName())
                .build();
    }

}
