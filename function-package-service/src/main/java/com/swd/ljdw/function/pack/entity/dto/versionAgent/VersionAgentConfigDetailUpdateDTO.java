package com.swd.ljdw.function.pack.entity.dto.versionAgent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置详情修改入参")
public class VersionAgentConfigDetailUpdateDTO {

    @ApiModelProperty(value = "代理配置详情id", required = true)
    private Long id;

    @ApiModelProperty(value = "周期id")
    private Long periodId;

    @ApiModelProperty(value = "代理价")
    private BigDecimal agentPrice;

}