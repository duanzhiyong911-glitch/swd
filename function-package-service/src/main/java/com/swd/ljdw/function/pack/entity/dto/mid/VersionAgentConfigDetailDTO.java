package com.swd.ljdw.function.pack.entity.dto.mid;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本代理配置详情")
public class VersionAgentConfigDetailDTO {

    @ApiModelProperty(value = "代理配置详情id")
    private Long id;

    @ApiModelProperty(value = "版本代理配置id")
    private Long versionAgentConfigId;

    @ApiModelProperty(value = "周期id")
    private Long periodId;

    @ApiModelProperty(value = "代理价")
    private BigDecimal agentPrice;

    @ApiModelProperty(value = "销售价")
    private BigDecimal salePrice;

    @ApiModelProperty(value = "折扣")
    private Integer discount;

}
