package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
@TableName("client_package")
@ApiModel(value = "Package对象", description = "套餐")
public class ClientPackage implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "pack_id", type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;

    @ApiModelProperty("套餐名称")
    @TableField("pack_name")
    private String packName;

    @ApiModelProperty("套餐类型")
    @TableField("pack_type")
    private Integer packType;

    @ApiModelProperty("适用类型;0.有线 1.无线 2.all")
    @TableField("wireless_type")
    private Integer wirelessType;

    @ApiModelProperty("是否为标配套餐;1.是 0.否")
    @TableField("standard")
    private Integer standard;

    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    @TableField("universal")
    private Integer universal;

    @ApiModelProperty("指导价")
    @TableField("guiding_price")
    private BigDecimal guidingPrice;

    @ApiModelProperty("成本价")
    @TableField("prime_price")
    private BigDecimal primePrice;

    @ApiModelProperty("套餐开始时间")
    @TableField("start_time")
    private Date startTime;

    @ApiModelProperty("套餐结束时间")
    @TableField("end_time")
    private Date endTime;

    @ApiModelProperty("套餐内容")
    @TableField("pack_content")
    private String packContent;

    @ApiModelProperty("逻辑删除(0.未删除，1.已删除)")
    @TableField(value = "deleted", select = false)
    @TableLogic
    private Integer deleted;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
