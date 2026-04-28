package com.swd.ljdw.function.pack.entity.dto.mid;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "增值服务代理配置详情")
public class ValueAddedAgentConfigDetailDTO {

    @ApiModelProperty(value = "代理配置详情id")
    private Long id;

    @ApiModelProperty(value = "增值服务代理配置id")
    private Long valueAddedAgentConfigId;

    @ApiModelProperty(value = "周期id")
    private Long periodId;

    @ApiModelProperty(value = "代理价")
    private BigDecimal agentPrice;

    @ApiModelProperty(value = "销售价")
    private BigDecimal salePrice;

    @ApiModelProperty(value = "折扣")
    private Integer discount;

}
