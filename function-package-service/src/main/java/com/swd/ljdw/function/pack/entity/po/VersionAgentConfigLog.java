package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@Builder
@ApiModel(value = "版本代理配置日志表")
@TableName(value = "t_saas_version_agent_config_log")
public class VersionAgentConfigLog {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private Long id;

    @TableField(value = "order_id")
    @ApiModelProperty(value = "订单id")
    private Long orderId;

    @TableField(value = "ent_id")
    @ApiModelProperty(value = "企业id")
    private Long entId;

    @TableField(value = "ent_level")
    @ApiModelProperty(value = "等级")
    private Integer entLevel;

    @TableField(value = "version_agent_config_id")
    @ApiModelProperty(value = "版本代理配置id")
    private Long versionAgentConfigId;

    @TableField(value = "version_agent_config_detail_id")
    @ApiModelProperty(value = "版本代理配置详情id")
    private Long versionAgentConfigDetailId;

    @TableField(value = "agent_price")
    @ApiModelProperty(value = "代理价")
    private BigDecimal agentPrice;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}