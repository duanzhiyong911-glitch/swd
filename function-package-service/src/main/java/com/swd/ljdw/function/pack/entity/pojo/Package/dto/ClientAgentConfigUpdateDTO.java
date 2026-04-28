package com.swd.ljdw.function.pack.entity.pojo.Package.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientAgentConfigUpdateDTO {
    @ApiModelProperty("主键id")
    private Long agentConfigId;

    @ApiModelProperty("代理价")
    private BigDecimal agentPrice;
}
