package com.swd.ljdw.api.pojo.location.business;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 停留详单
 * @author Leon 
 * 2017年10月29日 下午3:18:30
 */
public class StopDetail implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "车辆id")
	private Long carId;

	@ApiModelProperty(value = "开始停车时间", example = "yyyy-MM-dd HH:mm:ss UTC")
	private String startTime;

	@ApiModelProperty(value = "结束停车时间", example = "yyyy-MM-dd HH:mm:ss UTC")
	private String endTime;

	@ApiModelProperty(value = "停车时长")
	private Integer stopTime;

	@ApiModelProperty(value = "经度")
	private Double lon;

	@ApiModelProperty(value = "纬度")
	private Double lat;

	@ApiModelProperty(value = "校验的经度")
	private Double lonc;

	@ApiModelProperty(value = "校验的纬度")
	private Double latc;

	@ApiModelProperty(value = "状态")
	private String status;

	@ApiModelProperty(value = "车牌号码")
	private String carNO;

	@ApiModelProperty(value = "拓展字段")
	private String exData;

	public StopDetail() {
	}

	public StopDetail(Long carId, String startTime, String endTime, Integer stopTime, Double lon, Double lat) {
		this.carId = carId;
		this.startTime = startTime;
		this.endTime = endTime;
		this.stopTime = stopTime;
		this.lon = lon;
		this.lat = lat;
	}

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
		return DateUtil.format(DateUtil.parse(endTime), DatePattern.NORM_DATETIME_PATTERN);
	}

	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}

	public Integer getStopTime() {
		return stopTime;
	}

	public void setStopTime(Integer stopTime) {
		this.stopTime = stopTime;
	}

	public Double getLon() {
		return lon;
	}

	public void setLon(Double lon) {
		this.lon = lon;
	}

	public Double getLat() {
		return lat;
	}

	public void setLat(Double lat) {
		this.lat = lat;
	}
		
	public Double getLonc() {
		return lonc;
	}

	public void setLonc(Double lonc) {
		this.lonc = lonc;
	}

	public Double getLatc() {
		return latc;
	}

	public void setLatc(Double latc) {
		this.latc = latc;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCarNO() {
		return carNO;
	}

	public void setCarNO(String carNO) {
		this.carNO = carNO;
	}

	public String getExData() {
		return exData;
	}

	public void setExData(String exData) {
		this.exData = exData;
	}

	@Override
	public String toString() {
		return "StopDetail{" +
				"carId=" + carId +
				", startTime='" + startTime + '\'' +
				", endTime='" + endTime + '\'' +
				", stopTime=" + stopTime +
				", lon=" + lon +
				", lat=" + lat +
				", lonc=" + lonc +
				", latc=" + latc +
				", status='" + status + '\'' +
				", carNO='" + carNO + '\'' +
				'}';
	}
}
