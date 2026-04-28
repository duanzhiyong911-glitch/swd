package com.swd.ljdw.function.pack.entity.vo.versionAgent;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置详情返参")
public class VersionAgentConfigDetailVO {

    @ApiModelProperty(value = "代理配置详情id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "版本代理配置id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long versionAgentConfigId;

    @ApiModelProperty(value = "周期id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long periodId;

    @ApiModelProperty(value = "代理价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal agentPrice;

}