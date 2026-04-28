package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/1/4
 */
@Data
@ApiModel(description = "指令参数类型")
public class OrderParameterTypeVo {
    @ApiModelProperty("指令参数类型")
    private Integer parameterType;
    @ApiModelProperty("指令参数列表")
    private List<OrderParameterVo> parameterList;
}
