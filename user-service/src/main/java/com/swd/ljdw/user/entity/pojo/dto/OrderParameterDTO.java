package com.swd.ljdw.user.entity.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @author LSY
 * @since 2023/1/4
 */
@Data
@ApiModel(description = "指令参数")
public class OrderParameterDTO {
    @ApiModelProperty(value = "指令id", required = true)
    private Long orderId;
    @ApiModelProperty("指令参数集合(key为指令参数键，value为指令参数值)")
    private Map<String, Object> parameterMap;
}
