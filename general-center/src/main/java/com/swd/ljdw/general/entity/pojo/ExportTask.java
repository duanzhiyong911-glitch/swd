package com.swd.ljdw.general.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 导出任务
 * @Author ZCone
 * @Since 2023/7/1 14:51
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("导出任务")
@TableName("export_task")
public class ExportTask {

    @ApiModelProperty(value = "导出任务id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "任务名称")
    @TableField("taskName")
    private String taskName;

    @ApiModelProperty(value = "部门id")
    @TableField("deptId")
    private Long deptId;
    
    @ApiModelProperty(value = "组织id")
    @TableField("entId")
    private Long entId;
    
    
    @ApiModelProperty(value = "导出类型 参考枚举类型 ExportTaskConstant.ExportType中定义的枚举")
    @TableField("exportType")
    private Integer exportType;

    @ApiModelProperty(value = "条件参数值，格式：[{\"k1\",\"v1\"},{\"k2\",\"v2\"}]")
    @TableField(value = "parameterValue", updateStrategy = FieldStrategy.IGNORED)
    private String parameterValue;

    @ApiModelProperty(value = "导出方式：1.手动导出 2.定时导出")
    @TableField("exportMethod")
    private Integer exportMethod;

    @ApiModelProperty(value = "手动导出开始时间（UTC）")
    @TableField("exportStartTime")
    private Date exportStartTime;

    @ApiModelProperty(value = "手动导出结束时间（UTC）")
    @TableField("exportEndTime")
    private Date exportEndTime;

    @ApiModelProperty(value = "定时导出频率：1.每日 2.每周 3.每月")
    @TableField("exportFrequency")
    private String exportFrequency;

    @ApiModelProperty(value = "定时导出时间区间，时间区间格式：{\"timeSpan1\",\"timeSpan2\"}，时间格式：\"time1;time2\"，\"day1|time1;day2|time2\"")
    @TableField("exportTimeSpan")
    private String exportTimeSpan;

    @ApiModelProperty(value = "导出格式：1.Excel 2.PDF")
    @TableField("exportFormat")
    private Integer exportFormat;

    @ApiModelProperty(value = "是否邮箱推送：1.是 0.否")
    @TableField("emailPush")
    private Integer emailPush;

    @ApiModelProperty(value = "邮箱")
    @TableField(value = "email", updateStrategy = FieldStrategy.IGNORED)
    private String email;

    @ApiModelProperty(value = "任务状态：1.未开始 2.执行中 3.已完成 4.失败")
    @TableField("taskStatus")
    private Integer taskStatus;

    @ApiModelProperty(value = "创建时间（UTC）")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间（UTC）")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
    
    @ApiModelProperty(value = "执行开始时间（UTC）")
    @TableField(value = "beginTime", fill = FieldFill.INSERT_UPDATE)
    private Date beginTime;

    @ApiModelProperty(value = "user的JSON格式")
    @TableField(value = "jsonUser")
    private String jsonUser;
}
