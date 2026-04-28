package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/5/7
 */
@Data
@ApiModel("分配记录")
public class CarAllocateResDto {
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("批次id")
    private Long allocateId;
    @ApiModelProperty("分配数量")
    private Integer allocateCount;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作部门id")
    private Long operateDeptId;
    @ApiModelProperty("操作部门名称")
    private String operateDeptName;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("操作账号id")
    private Long operateEmployeeId;
    @ApiModelProperty("操作账号名称")
    private String operateEmployeeName;
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("目标部门id")
    private Long targetDeptId;
    @ApiModelProperty("目标部门名称")
    private String targetDeptName;
    @ApiModelProperty("创建时间")
    private String createTime;
}
