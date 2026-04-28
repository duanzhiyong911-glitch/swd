package com.swd.ljdw.alarm.entity.dto.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 导出任务邮箱推送
 * @Author ZCone
 * @Since 2023/7/7 14:22
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportTaskPushDto {

    @ApiModelProperty(value = "任务名称")
    private String taskName;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "导出类型：1.运行总览 2.里程统计 3.超速详单 4.停留详单 5.ACC统计 6.行程统计 7.怠速统计 8.离线统计 9.报警总览 10.报警统计 11.报警详单 12.温度统计 13.条码统计 14.驾驶行为 15.充电统计 16.出入围栏统计 17.出入围栏详单 18.围栏报警详单 19.线路统计 20.人员打卡 21.打卡明细 22.打卡汇总")
    private Integer exportType;

    @ApiModelProperty(value = "手动/定时导出开始时间（UTC）")
    private Date exportStartTime;

    @ApiModelProperty(value = "手动/定时导出结束时间（UTC）")
    private Date exportEndTime;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "oss文件链接")
    private String ossUrl;

    @ApiModelProperty(value = "导出任务关联设备数量")
    private Integer exportTaskCarCount;

    @ApiModelProperty(value = "创建时间（UTC）")
    private Date createTime;

    @ApiModelProperty(value = "用户昵称")
    private String name;

    @ApiModelProperty(value = "语言")
    private String lang;

}
