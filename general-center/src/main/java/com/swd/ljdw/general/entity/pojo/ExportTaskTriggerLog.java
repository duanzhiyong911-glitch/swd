package com.swd.ljdw.general.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 导出任务执行日志
 * @Author ZCone
 * @Since 2023/7/1 15:32
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "导出任务执行日志表")
@TableName("export_task_trigger_log")
public class ExportTaskTriggerLog {

    @ApiModelProperty(value = "导出任务执行日志id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "导出任务id")
    @TableField("taskId")
    private Long taskId;

    @ApiModelProperty(value = "任务名称")
    @TableField("taskName")
    private String taskName;

    @ApiModelProperty(value = "组织id")
    @TableField("entId")
    private Long entId;

    @ApiModelProperty(value = "导出类型：1.运行总览 2.里程统计 3.超速详单 4.停留详单 5.ACC统计 6.行程统计 7.怠速统计 8.离线统计 9.报警总览 10.报警统计 11.报警详单 12.温度统计 13.条码统计 14.驾驶行为 15.充电统计 16.出入围栏统计 17.出入围栏详单 18.围栏报警详单 19.线路统计 20.人员打卡 21.打卡明细 22.打卡汇总")
    @TableField("exportType")
    private Integer exportType;

    @ApiModelProperty(value = "条件参数值，格式：[{\"k1\",\"v1\"},{\"k2\",\"v2\"}]")
    @TableField("parameterValue")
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

    @ApiModelProperty(value = "邮箱")
    @TableField("email")
    private String email;

    @ApiModelProperty(value = "任务状态：1.未开始 2.执行中 3.已完成 4.失败")
    @TableField("taskStatus")
    private Integer taskStatus;

    @ApiModelProperty(value = "oss对象名称")
    @TableField("ossObjectName")
    private String ossObjectName;

    @ApiModelProperty(value = "oss文件链接")
    @TableField("ossUrl")
    private String ossUrl;

    @ApiModelProperty(value = "创建时间（UTC）")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间（UTC）")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
