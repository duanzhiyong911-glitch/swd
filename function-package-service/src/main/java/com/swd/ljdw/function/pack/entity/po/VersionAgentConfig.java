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
@ApiModel(value = "版本代理配置表")
@TableName(value = "t_saas_version_agent_config")
public class VersionAgentConfig {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private Long id;

    @TableField(value = "ent_id")
    @ApiModelProperty(value = "企业id")
    private Long entId;

    @TableField(value = "ent_type")
    @ApiModelProperty(value = "企业类型")
    private Integer entType;

    @TableField(value = "ent_name")
    @ApiModelProperty(value = "企业名称")
    private String entName;

    @ApiModelProperty(value = "企业层级")
    private Integer entLevel;

    @TableField(value = "ent_parent_id")
    @ApiModelProperty(value = "企业父级id")
    private Long entParentId;

    @TableField(value = "version_id")
    @ApiModelProperty(value = "版本id")
    private Long versionId;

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