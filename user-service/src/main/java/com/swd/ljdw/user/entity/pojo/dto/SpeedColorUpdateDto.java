package com.swd.ljdw.user.entity.pojo.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SpeedColorUpdateDto {
    @ApiModelProperty(value = "展示框")
    private Integer speedColorShow;
    @ApiModelProperty(value = "类型")
    private Integer speedColorType;
    @ApiModelProperty(value = "值")
    private String speedColorValue;
}
