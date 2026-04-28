package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("型号别名响应实体")
public class MachineAliasRes {

    @ApiModelProperty(value = "id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "设备类型id")
    private Integer machineTypeId;

    @ApiModelProperty(value = "设备名称,原型号名称")
    private String machineTypeName;

    @ApiModelProperty(value = "型号别名")
    private String alias;
}
