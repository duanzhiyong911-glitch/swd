package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description tempHumiStatisticsDto
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TempHumidStatisticsDto {
    // 设备id
    @ApiModelProperty(value = "设备id")
    private Long deviceId;
    // 设备类型（0，主设备；1，子标签）默认0
    @ApiModelProperty(value = "设备类型（0，主设备；1，子标签）默认0")
    private Integer deviceType;
    // 开始时间UTC0
    @ApiModelProperty(value = "开始时间UTC0")
    private String startTime;
    // 结束时间UTC0
    @ApiModelProperty(value = "结束时间UTC0")
    private String endTime;
    // 地图编号（默认1）
    @ApiModelProperty(value = "地图编号（默认1）")
    private Integer mapType;
    // 是否过滤轨迹飘逸（默认false）
    @ApiModelProperty(value = "是否过滤轨迹飘逸（默认false）")
    private Boolean filter;
    // 时间间隔（s）
    @ApiModelProperty(value = "时间间隔（s）")
    private Long interval;
}
