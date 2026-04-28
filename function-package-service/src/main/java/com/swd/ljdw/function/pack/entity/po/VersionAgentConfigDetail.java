package com.swd.ljdw.function.pack.entity.po;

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
@TableName(value = "t_saas_version_agent_config_detail")
public class VersionAgentConfigDetail {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "代理配置详情id")
    private Long id;

    @TableField(value = "version_agent_config_id")
    @ApiModelProperty(value = "版本代理配置id")
    private Long versionAgentConfigId;

    @TableField(value = "period_id")
    @ApiModelProperty(value = "周期id")
    private Long periodId;

    @TableField(value = "agent_price")
    @ApiModelProperty(value = "代理价")
    private BigDecimal agentPrice;

//    @TableField(value = "sale_price")
//    @ApiModelProperty(value = "销售价")
//    private BigDecimal salePrice;
//
//    @TableField(value = "discount")
//    @ApiModelProperty(value = "折扣")
//    private Integer discount;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}