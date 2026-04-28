package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Data
@ApiModel("设备分配详情响应实体")
public class CarAllocateDetailDto {
    @ApiModelProperty("批次号")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long allocateId;
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("设备类型id")
    private Integer machineTypeId;
    @ApiModelProperty("设备类型")
    private String machineTypeName;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("原部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long originDeptId;
    @ApiModelProperty("原部门名称")
    private String originDeptName;
}
