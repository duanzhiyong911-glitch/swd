package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/5/30
 */
@Data
@ApiModel(description = "范围")
public class Range {
    @ApiModelProperty(value = "起始值", required = true)
    private String start;
    @ApiModelProperty(value = "截止值", required = true)
    private String end;
}
