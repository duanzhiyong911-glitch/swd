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
@ApiModel("指令批量复制接口请求实体")
public class CopyOrderConfigReqDto {
    @ApiModelProperty(value = "目标设备型号", required = true)
    private Integer machineTypeId;
    @ApiModelProperty(value = "需要复制的指令id列表", required = true)
    private List<Long> orderIdList;
}
