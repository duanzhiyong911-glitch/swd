package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class FleetMonitorCarStatusDto implements Serializable {

    @ApiModelProperty("状态（0未在线，1在线，2未激活）")
    private Integer status;

    @ApiModelProperty("速度（km/h）")
    private Integer speed = 0;

    @ApiModelProperty("定位时间--定位时间")
    private Long pointTime;
    @ApiModelProperty("定位时间--定位时间")
    private Long heartTime;

    @ApiModelProperty("原始经度")
    private Double lat;

    @ApiModelProperty("校准经度")
    private Double latc;

    @ApiModelProperty("原始纬度")
    private Double lon;

    @ApiModelProperty("校准纬度")
    private Double lonc;

    @ApiModelProperty("方向")
    private Integer dir;

    @ApiModelProperty("今日里程(米)")
    private Integer todayMileages;

    @ApiModelProperty("总里程(米)")
    private Integer totalMileage;

    public FleetMonitorCarStatusDto() {

    }

    public FleetMonitorCarStatusDto(Integer status, Integer speed, Integer todayMileages, Integer totalMileage) {
        this.status = status;
        this.speed = speed;
        this.todayMileages = todayMileages;
        this.totalMileage = totalMileage;
    }
}
