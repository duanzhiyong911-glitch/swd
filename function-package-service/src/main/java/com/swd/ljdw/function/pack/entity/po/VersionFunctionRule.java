package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author zcone
 */
@Deprecated
@Data
@ApiModel(value = "版本功能规则表")
@TableName(value = "t_saas_version_function_rule")
public class VersionFunctionRule {

    @TableId(value = "rule_id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private Long ruleId;

    @TableField(value = "version_id")
    @ApiModelProperty(value = "版本id")
    private Long versionId;

    @TableField(value = "valid_duration")
    @ApiModelProperty(value = "有效时长")
    private String validDuration;

    @TableField(value = "valid_duration_unit")
    @ApiModelProperty(value = "生效规则")
    private Integer validDurationUnit;

    @TableField(value = "calculate_by_month")
    @ApiModelProperty(value = "按月计算")
    private Integer calculateByMonth;

    @TableField(value = "param")
    @ApiModelProperty(value = "功能参数")
    private String param;

    @TableField(value = "valid_type")
    @ApiModelProperty(value = "生效类型")
    private Integer validType;

    @TableField(value = "remark")
    @ApiModelProperty(value = "备注")
    private String remark;

    @TableField(value = "deleted")
    @TableLogic
    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Integer deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}