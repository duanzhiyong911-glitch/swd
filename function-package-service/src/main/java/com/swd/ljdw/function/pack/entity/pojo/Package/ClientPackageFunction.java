package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * C端-功能套餐关联表
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("client_package_function")
@ApiModel(value = "PackageFunction对象", description = "功能套餐关联表")
public class ClientPackageFunction implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("功能套餐关联id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("功能id")
    @TableField("func_id")
    private Long funcId;

    @ApiModelProperty("功能规则id")
    @TableField("rule_id")
    private Long ruleId;

    @ApiModelProperty("套餐id")
    @TableField("pack_id")
    private Long packId;

    @TableField(value = "deleted",select = false)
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
