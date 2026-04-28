package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class TaskDeleteDto {

    @ApiModelProperty("主键ids")
    private String ids;

}
