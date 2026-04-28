package com.swd.ljdw.device.entity.dto.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("型号功能信息请求实体")
public class MachineFunctionReqDto {

    @ApiModelProperty(value = "设备类型id")
    private Integer machineTypeId;

    @ApiModelProperty(value = "功能id")
    private Long functionId;

}
