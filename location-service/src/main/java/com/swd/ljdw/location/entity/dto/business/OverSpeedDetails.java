package com.swd.ljdw.location.entity.dto.business;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class OverSpeedDetails {
    // ap需要字段
    @ApiModelProperty(value = "车辆id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty(value = "imei号")
    private String imei;
    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String pointDt;
    @ApiModelProperty(value = "经度")
    private Double lon;
    @ApiModelProperty(value = "纬度")
    private Double lat;
    @ApiModelProperty(value = "校准经度")
    private Double lonc;
    @ApiModelProperty(value = "校准纬度")
    private Double latc;
    @ApiModelProperty("速度（km/h）")
    private Integer speed;
    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;
    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;

    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("限速（km/h)")
    private Double speedLimit;
    @ApiModelProperty("时长")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long duration;
    @ApiModelProperty("距离（km）")
    private Integer distance;
    @ApiModelProperty("开始经度")
    private Double startLon;
    @ApiModelProperty("开始纬度")
    private Double startLat;
    @ApiModelProperty("结束经度")
    private Double endLon;
    @ApiModelProperty("结束纬度")
    private Double endLat;
    @ApiModelProperty("创建时间")
    private Date createTime;
}
