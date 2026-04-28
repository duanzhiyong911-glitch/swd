package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/24
 */
@Data
@ApiModel("单条指令删除接口")
public class DeleteOrderConfigReqDto {
    @ApiModelProperty(value = "指令id", required = true)
    private Long orderId;
}
