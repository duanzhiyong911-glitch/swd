package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class TaskReExecuteDto {

    @ApiModelProperty("任务id")
    private Long taskId;

}
