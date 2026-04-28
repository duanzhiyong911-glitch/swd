package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * 告警详单参数
 * @author: saiuna
 * @Date: 2020/10/10  14:10
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TempHumidAlarmDetailDto {
    
    // 设备id
    @ApiModelProperty("设备id")
    private Long deviceId;
    // 设备类型（0，主设备；1，子标签）默认0
    @ApiModelProperty("设备类型（0，主设备；1，子标签）默认0")
    private Integer deviceType;
    // 开始时间UTC0
    @ApiModelProperty("开始时间UTC0")
    private String startTime;
    // 结束时间UTC0
    @ApiModelProperty("结束时间UTC0")
    private String endTime;
    // 地图编号（默认1）
    @ApiModelProperty("地图编号（默认1）")
    private Integer mapType;
    // 超温类型（1，高温；2，低温）不传为全部显示
    @ApiModelProperty("超温类型（1，高温；2，低温）不传为全部显示")
    private Integer alarmType;
    @ApiModelProperty(value = "数量", example = "20")
    private Integer pageSize;
    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageIndex;

}
