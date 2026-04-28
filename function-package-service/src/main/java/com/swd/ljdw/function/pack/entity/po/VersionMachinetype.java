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
@ApiModel(value = "版本设备关联表")
@TableName(value = "t_saas_version_machinetype")
public class VersionMachinetype {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "版本功能关联id")
    private Long id;

    @TableField(value = "machineTypeId")
    @ApiModelProperty(value = "设备类型id")
    private Integer machineTypeId;

    @TableField(value = "versionId")
    @ApiModelProperty(value = "版本id")
    private Long versionId;

    @TableField(value = "createTime", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}