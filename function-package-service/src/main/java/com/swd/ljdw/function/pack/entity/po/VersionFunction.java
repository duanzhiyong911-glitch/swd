package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本功能关联表")
@TableName(value = "t_saas_version_function")
public class VersionFunction {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "版本功能关联id")
    private Long id;

    @TableField(value = "func_id")
    @ApiModelProperty(value = "功能id")
    private Long funcId;

//    @TableField(value = "rule_id")
//    @ApiModelProperty(value = "功能规则id")
//    private Long ruleId;

    @TableField(value = "version_id")
    @ApiModelProperty(value = "版本id")
    private Long versionId;

    @TableField(value = "deleted")
    @TableLogic
    @ApiModelProperty(value = "是否删除")
    private Integer deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}