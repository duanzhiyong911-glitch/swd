package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author lrk
 * @date 2025/6/20
 */
@Data
public class SupervisorQueryDto {

    @NotBlank
    @ApiModelProperty("监管员名称")
    private String supervisorNickName;

}
