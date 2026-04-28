package com.swd.ljdw.function.pack.entity.dto.versionAgent;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置详情新增入参")
public class VersionAgentConfigDetailSaveDTO {

    @ApiModelProperty(value = "周期id", required = true)
    private Long periodId;

    @ApiModelProperty(value = "代理价", required = true)
    private BigDecimal agentPrice;

}