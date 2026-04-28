package com.swd.ljdw.general.entity.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Description 导出任务vo
 * @Author ZCone
 * @Since 2023/7/1 16:13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("导出任务vo")
public class ExportTaskVO {

    @ApiModelProperty(value = "导出任务id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "任务名称")
    private String taskName;

    @ApiModelProperty(value = "部门id")
    private Long deptId;

    @ApiModelProperty(value = "导出类型：1.运行总览 2.里程统计 3.超速详单 4.停留详单 5.ACC统计 6.行程统计 7.怠速统计 8.离线统计 9.报警总览 10.报警统计 11.报警详单 12.温度统计 13.条码统计 14.驾驶行为 15.充电统计 16.出入围栏统计 17.出入围栏详单 18.围栏报警详单 19.线路统计 20.人员打卡 21.打卡明细 22.打卡汇总")
    private Integer exportType;

    @ApiModelProperty(value = "条件参数值，格式：[{\"k1\",\"v1\"},{\"k2\",\"v2\"}]")
    private String parameterValue;

    @ApiModelProperty(value = "导出方式：1.手动导出 2.定时导出")
    private Integer exportMethod;

    @ApiModelProperty(value = "手动导出开始时间（UTC）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date exportStartTime;

    @ApiModelProperty(value = "手动导出结束时间（UTC）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date exportEndTime;

    @ApiModelProperty(value = "定时导出频率：1.每日 2.每周 3.每月")
    private String exportFrequency;

    @ApiModelProperty(value = "定时导出时间区间，时间区间格式：{\"timeSpan1\",\"timeSpan2\"}，时间格式：\"time1;time2\"，\"day1|time1;day2|time2\"")
    private String exportTimeSpan;

    @ApiModelProperty(value = "导出格式：1.Excel 2.PDF")
    private Integer exportFormat;

    @ApiModelProperty(value = "是否邮箱推送：1.是 0.否")
    private Integer emailPush;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "任务状态：1.未开始 2.执行中 3.已完成 4.失败")
    private Integer taskStatus;

    @ApiModelProperty(value = "创建时间（UTC）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新时间（UTC）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @ApiModelProperty(value = "导出任务关联设备数量")
    private Integer exportTaskCarCount;

    @ApiModelProperty(value = "导出任务关联设备表VO")
    private List<ExportTaskCarVO> exportTaskCarVOList;
}
