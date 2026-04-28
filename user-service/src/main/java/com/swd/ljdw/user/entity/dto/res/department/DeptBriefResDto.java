package com.swd.ljdw.user.entity.dto.res.department;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("部门简要信息")
public class DeptBriefResDto {
    @ApiModelProperty("部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long deptId;
    @ApiModelProperty("部门名称")
    private String deptName;
}
