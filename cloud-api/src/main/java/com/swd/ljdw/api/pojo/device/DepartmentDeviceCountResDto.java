package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/2/29
 */
@Data
@ApiModel("获取部门直属设备数量接口响应实体")
public class DepartmentDeviceCountResDto {
    @ApiModelProperty("部门id")
    private Long deptId;
    @ApiModelProperty("设备数量")
    private Integer deviceCount;
}
