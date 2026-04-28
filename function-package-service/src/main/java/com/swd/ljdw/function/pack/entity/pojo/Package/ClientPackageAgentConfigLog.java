package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName ClientAgentConfigLog
 * @Author wuyz
 * @Date 2023/4/17 16:03
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "client_package_agent_config_log")
public class ClientPackageAgentConfigLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    @TableField(value = "order_id")
    @ApiModelProperty(value = "订单id")
    private Long orderId;

    @TableField(value = "package_agent_config_id")
    @ApiModelProperty(value = "套餐代理配置id")
    private Long packageAgentConfigId;

    @TableField(value = "ent_id")
    @ApiModelProperty(value = "企业id")
    private Long entId;

    @TableField(value = "level")
    @ApiModelProperty(value = "等级")
    private Integer level;

    @TableField(value = "agent_price")
    @ApiModelProperty(value = "代理价")
    private BigDecimal agentPrice;

    @TableField(value = "sale_price")
    @ApiModelProperty(value = "销售价")
    private BigDecimal salePrice;

    @TableField(value = "discount")
    @ApiModelProperty(value = "折扣")
    private Integer discount;

    @TableField(value = "create_time",fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
