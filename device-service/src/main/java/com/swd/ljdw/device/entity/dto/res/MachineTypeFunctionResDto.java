package com.swd.ljdw.device.entity.dto.res;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("型号功能信息列表响应实体")
public class MachineTypeFunctionResDto {

    @ApiModelProperty(value = "功能列表")
    private List<MachineFunctionResDto> functionList;

    @ApiModelProperty(value = "型号id")
    private Integer machineTypeId;

}
