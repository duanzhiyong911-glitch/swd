package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarAlarmDTO {
    @ApiModelProperty(name = "carId", value = "车辆Id", required = true)
    private Long carId;

    @ApiModelProperty(name = "startTime", value = "开始时间(UTC时间)", required = true)
    private String startTime;

    @ApiModelProperty(name = "endTime", value = "结束时间(UTC时间)", required = true)
    private String endTime;

    @ApiModelProperty(name = "alarmTypes", value = "告警类型", required = false)
    private String alarmTypes;

    @ApiModelProperty(name = "pageSize", value = "请求页数（默认第一页）", required = false)
    private Integer pageSize;

    @ApiModelProperty(name = "pageIndex", value = "每页显示数量（默认20）", required = false)
    private Integer pageIndex;

    @ApiModelProperty(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = true)
    private Integer mapType;
}
