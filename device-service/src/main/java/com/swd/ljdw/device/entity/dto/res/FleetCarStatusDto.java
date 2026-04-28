package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class FleetCarStatusDto implements Serializable {

    @ApiModelProperty("状态（0未在线，1在线，2未激活）")
    private Integer status;

    @ApiModelProperty("速度（km/h）")
    private Integer speed = 0;

    @ApiModelProperty("总里程(米)")
    private Integer totalMileage;

    @ApiModelProperty("心跳时间--信号时间")
    private Long heartTime;

    @ApiModelProperty("定位时间--定位时间")
    private Long pointTime;

    @ApiModelProperty("原始经度")
    private Double lat;

    @ApiModelProperty("校准经度")
    private Double latc;

    @ApiModelProperty("原始纬度")
    private Double lon;

    @ApiModelProperty("校准纬度")
    private Double lonc;

    @ApiModelProperty("今日里程(米)")
    private Integer todayMileages;

    @ApiModelProperty("耗油量")
    private Double oil;

    @ApiModelProperty("持续时间（秒）")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long duration;

    @ApiModelProperty("方向")
    private Integer dir;
}
