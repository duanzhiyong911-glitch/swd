package com.swd.ljdw.function.pack.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * C端-代理配置表;
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ClientAgentConfigDTO对象", description = "代理配置表;")
public class ClientAgentConfigDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键id")
    private Long agentConfigId;

    @ApiModelProperty("企业id（服务商）")
    private Long entId;

    @ApiModelProperty("所属一级服务商的id（标记代理链路）")
    private Long belongServiceId;

    @ApiModelProperty("代理价")
    private BigDecimal agentPrice;

    @ApiModelProperty("销售价")
    private BigDecimal salePrice;

    @ApiModelProperty("折扣")
    private Integer discount;

}
