package com.swd.ljdw.location.entity.dto.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class HistoryTraceReq {
    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "时间间隔")
    private Long timeInterval;

    @ApiModelProperty(value = "设备IMEI号")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "导出类型，1：全选，2：自定义")
    private Integer exportType;

    @ApiModelProperty(value = "状态参数")
    private String stateParams;

    @ApiModelProperty(value = "是否需要地址解析")
    private Boolean needAddress;


    @ApiModelProperty(value = "地图编号", example = "1", required = false)
    private Integer mapType;

    @ApiModelProperty(value = "是否过滤轨迹漂移", example = "true", required = false)
    private Boolean filter;

    @ApiModelProperty(value = "停留间隔", example = "60", required = false)
    private Long interval;

    @ApiModelProperty(value = "定位类型：0：卫星定位，1：卫星定位+LBS，2：卫星定位+LBS+WIFI", example = "0", required = false)
    private Integer pointType;

    @ApiModelProperty(value = "起点", example = "50", required = false)
    private String threshold;
}
