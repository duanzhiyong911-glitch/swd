package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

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
@ApiModel(value = "PackageAgentConfig对象", description = "套餐代理配置")
public class ClientPackageAgentConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键id")
    @TableId(value = "agent_config_id", type = IdType.ASSIGN_ID)
    private Long agentConfigId;

    @ApiModelProperty(value = "企业id")
    @TableField(value = "ent_id")
    private Long entId;

    @ApiModelProperty(value = "企业类型")
    @TableField(value = "ent_type")
    private Integer entType;

    @ApiModelProperty(value = "企业名称")
    @TableField(value = "ent_name")
    private String entName;

    @ApiModelProperty(value = "企业父级id")
    @TableField(value = "ent_parent_id")
    private Long entParentId;

    @ApiModelProperty(value = "套餐id")
    @TableField(value = "pack_id")
    private Long packId;

    @ApiModelProperty("代理价")
    @TableField(value = "agent_price")
    private BigDecimal agentPrice;

    @ApiModelProperty("销售价")
    @TableField(value = "sale_price")
    private BigDecimal salePrice;

    @ApiModelProperty("折扣")
    @TableField(value = "discount")
    private Integer discount;

    @ApiModelProperty("销售状态;1.上级 0.下架")
    @TableField(value = "on_sale")
    private Integer onSale;

    @ApiModelProperty("逻辑删除(0.未删除，1.已删除)")
    @TableField(value = "deleted",select = false)
    @TableLogic
    private Integer deleted;

    @ApiModelProperty("创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
