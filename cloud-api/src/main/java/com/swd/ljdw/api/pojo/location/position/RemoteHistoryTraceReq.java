package com.swd.ljdw.api.pojo.location.position;

import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description RemoteHistoryTraceReq
 * @Author wangyi
 * @Date 2025-02-17
 */
@Data
public class RemoteHistoryTraceReq {
    @ApiModelProperty(value = "车辆编号", required = true)
    private Long carId;
    
    @ApiModelProperty(value = "开始时间", required = true)
    private String startTime;
    
    @ApiModelProperty(value = "结束时间", required = true)
    private String endTime;
    
    @ApiModelProperty(value = "时间间隔")
    private Long interval;
    
    @ApiModelProperty(value = "设备IMEI号")
    private String imei;
    
    @ApiModelProperty(value = "设备名称")
    private String machineName;
    
    private TokenUser user;
    
    private String token;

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
    @ApiModelProperty(value = "时间间隔")
    private Long timeInterval;
    @ApiModelProperty(value = "定位类型：0：GPS，1：GPS+LBS，2：GPS+LBS+WIFI，3：GPS+WIFI", example = "0", required = false)
    private Integer pointType;
    @ApiModelProperty(value = "起点", example = "50", required = false)
    private String threshold;
}
