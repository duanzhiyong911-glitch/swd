package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class InstructResultDto {
    @ApiModelProperty(value = "结果代码（-1：终端未回复）", example = "-1")
    private Integer resCode;
}
