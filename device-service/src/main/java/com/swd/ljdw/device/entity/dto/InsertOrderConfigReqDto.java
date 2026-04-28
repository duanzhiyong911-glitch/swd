package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/24
 */
@Data
@ApiModel("指令批量新增接口请求实体")
public class InsertOrderConfigReqDto {
    @ApiModelProperty(value = "指令型号id", required = true)
    private Integer machineTypeId;
    @ApiModelProperty(value = "指令配置列表", required = true)
    private List<OrderConfigReqDto> orderConfigList;
}
