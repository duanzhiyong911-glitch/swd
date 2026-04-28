package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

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
@Getter
@Setter
@Accessors(chain = true)
@TableName("client_package_agent_config")
@ApiModel(value = "ClientAgentConfigCreateDTO对象", description = "C端-代理配置表;")
public class ClientAgentConfigCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "服务商id",required = true)
    private Long serviceProviderId;


    @ApiModelProperty(value = "上级服务商id",required = true)
    private Long parentId;

    @ApiModelProperty(value = "套餐id",required = true)
    private Long packId;

    @ApiModelProperty("代理价")
    private BigDecimal agentPrice;

}
