package com.swd.ljdw.function.pack.entity.dto.profit;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
public class VersionAgentConfigProfitDTO {

    @ApiModelProperty("代理配置主键id")
    private Long agentConfigId;
    @ApiModelProperty("服务商id")
    private Long entId;
    @ApiModelProperty("企业类型")
    private Integer entType;
    @ApiModelProperty("企业名称")
    private String entName;
    @ApiModelProperty("企业父级id")
    private Long entParentId;
    @ApiModelProperty("版本id")
    private Long versionId;
    @ApiModelProperty("周期id")
    private Long periodId;
    @ApiModelProperty("代理价")
    private BigDecimal agentPrice;

}
