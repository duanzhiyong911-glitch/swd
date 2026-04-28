package com.swd.ljdw.general.entity.pojo;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 导出任务执行日志DTO
 * @Author ZCone
 * @Since 2023/7/3 9:45
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "导出任务执行日志DTO")
public class ExportTaskTriggerLogDTO extends TimeRangePageDto {

    @ApiModelProperty(value = "导出任务执行日志id")
    private Long id;

    @ApiModelProperty(value = "导出任务id")
    private Long taskId;

    @ApiModelProperty(value = "部门id")
    private Long entId;

    @ApiModelProperty(value = "导出类型：1.运行总览 2.里程统计 3.超速详单 4.停留详单 5.ACC统计 6.行程统计 7.怠速统计 8.离线统计 9.报警总览 10.报警统计 11.报警详单 12.温度统计 13.条码统计 14.驾驶行为 15.充电统计 16.出入围栏统计 17.出入围栏详单 18.围栏报警详单 19.线路统计 20.人员打卡 21.打卡明细 22.打卡汇总")
    private Integer exportType;

}
