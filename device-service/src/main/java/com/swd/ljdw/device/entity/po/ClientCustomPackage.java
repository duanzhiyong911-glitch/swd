package com.swd.ljdw.device.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
 * C端-自定义套餐表
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("client_custom_package")
@ApiModel(value = "ClientCustomPackage对象", description = "C端-自定义套餐表")
public class ClientCustomPackage implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "packId", type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;

    @ApiModelProperty("套餐名称")
    @TableField("packName")
    private String packName;

    @ApiModelProperty("套餐类型")
    @TableField("packType")
    private Integer packType;

    @ApiModelProperty("适用类型;0.有线 1.无线 2.all")
    @TableField("wirelessType")
    private Integer wirelessType;

    @ApiModelProperty("是否为标配套餐;1.是 0.否")
    @TableField("standard")
    private Integer standard;

    @ApiModelProperty("指导价")
    @TableField("guidingPrice")
    private BigDecimal guidingPrice;

    @ApiModelProperty("成本价")
    @TableField("primePrice")
    private BigDecimal primePrice;

    @ApiModelProperty("套餐开始时间")
    @TableField("startTime")
    private Date startTime;

    @ApiModelProperty("套餐结束时间")
    @TableField("endTime")
    private Date endTime;

    @ApiModelProperty("套餐内容")
    @TableField("packContent")
    private String packContent;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    @TableField("universal")
    private Integer universal;

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @TableField(value = "deleted",select = false)
    @TableLogic
    private Integer deleted;
}
