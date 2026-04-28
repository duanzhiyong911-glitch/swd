package com.swd.ljdw.user.entity.pojo.query;


import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

public class OilStaReq implements Serializable {
    private static final long serialVersionUID = 1831680235545254026L;
    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
    @ApiModelProperty(value = "speed")
    private Integer speed;
    /***/
    @ApiModelProperty(value = "seconds")
    private Integer seconds;

    /**油量变化阈值*/
    @ApiModelProperty(value = "油量变化阈值")
    private Integer threshold;

    @ApiModelProperty(value = "是否过滤")
    private Boolean filter;

    /**时间间隔 s*/
    @ApiModelProperty(value = "时间间隔(s)")
    private Long interval;

    @ApiModelProperty(value = "时区偏移(s)")
    private Integer timeZoneSecond;

    /**加油速率*/
    @ApiModelProperty(value = "最小加油速率(L/s)")
    private Double minRate;

    /**加油速率*/
    @ApiModelProperty(value = "最大加油速率(L/s)")
    private Double maxRate;

    /**油量变化时长， 秒数*/
    @ApiModelProperty(value = "油量变化时长(秒)")
    private Long changeSecondTime;


    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getMapType() {
        return mapType;
    }

    public void setMapType(Integer mapType) {
        this.mapType = mapType;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public Integer getSeconds() {
        return seconds;
    }

    public void setSeconds(Integer seconds) {
        this.seconds = seconds;
    }

    public Integer getThreshold() {
        return threshold;
    }

    public void setThreshold(Integer threshold) {
        this.threshold = threshold;
    }

    public Boolean getFilter() {
        return filter;
    }

    public void setFilter(Boolean filter) {
        this.filter = filter;
    }

    public Long getInterval() {
        return interval;
    }

    public void setInterval(Long interval) {
        this.interval = interval;
    }

    public Integer getTimeZoneSecond() {
        return timeZoneSecond;
    }

    public void setTimeZoneSecond(Integer timeZoneSecond) {
        this.timeZoneSecond = timeZoneSecond;
    }

    public Double getMinRate() {
        return minRate;
    }

    public void setMinRate(Double minRate) {
        this.minRate = minRate;
    }

    public Double getMaxRate() {
        return maxRate;
    }

    public void setMaxRate(Double maxRate) {
        this.maxRate = maxRate;
    }

    public Long getChangeSecondTime() {
        return changeSecondTime;
    }

    public void setChangeSecondTime(Long changeSecondTime) {
        this.changeSecondTime = changeSecondTime;
    }
}
