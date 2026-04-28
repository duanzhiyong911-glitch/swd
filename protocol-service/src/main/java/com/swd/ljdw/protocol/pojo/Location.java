package com.swd.ljdw.protocol.pojo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 位置信息汇报消息
 *
 */
public class Location {
	
	private String imei;
	
	private Double latitude;
	
	private Double longitude;
	
	private Integer high;
	
	private Integer speed;
	
	private Integer direction;
	
	private Long longTime;

	private Integer locateType;
	
	private Set<Integer> alarmSet;

	private Map<String, String> exDataMap;

	private Set<Integer> statusSet;

	/**
	 * 运动状态 0静止 1运动
	 */
	private String movingStatus;

	/**
	 * 运动累计时间
	 */
	private String movingTime;


	public Location() {
		this.alarmSet = new HashSet<Integer>();
		this.exDataMap = new HashMap<String, String>();
		this.statusSet = new HashSet<Integer>();
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public Integer getHigh() {
		return high;
	}

	public void setHigh(Integer high) {
		this.high = high;
	}

	public Integer getSpeed() {
		return speed;
	}

	public void setSpeed(Integer speed) {
		this.speed = speed;
	}

	public Integer getDirection() {
		return direction;
	}

	public void setDirection(Integer direction) {
		this.direction = direction;
	}

	public Long getLongTime() {
		return longTime;
	}

	public void setLongTime(Long longTime) {
		this.longTime = longTime;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getLocateType() {
		return locateType;
	}

	public void setLocateType(Integer locateType) {
		this.locateType = locateType;
	}

	public Set<Integer> getAlarmSet() {
		return alarmSet;
	}

	public void setAlarmSet(Set<Integer> alarmSet) {
		this.alarmSet = alarmSet;
	}

	public Map<String, String> getExDataMap() {
		return exDataMap;
	}

	public void setExDataMap(Map<String, String> exDataMap) {
		this.exDataMap = exDataMap;
	}

	public Set<Integer> getStatusSet() {
		return statusSet;
	}

	public void setStatusSet(Set<Integer> statusSet) {
		this.statusSet = statusSet;
	}

	public String getMovingStatus() {
		return movingStatus;
	}

	public void setMovingStatus(String movingStatus) {
		this.movingStatus = movingStatus;
	}

	public String getMovingTime() {
		return movingTime;
	}

	public void setMovingTime(String movingTime) {
		this.movingTime = movingTime;
	}

	@Override
	public String toString() {
		return "LocationMsg{" +
				", latitude=" + latitude +
				", longitude=" + longitude +
				", high=" + high +
				", speed=" + speed +
				", direction=" + direction +
				", longTime=" + longTime +
				", imei='" + imei + '\'' +
				", locateType=" + locateType +
				", alarmSet=" + alarmSet +
				", exDataMap=" + exDataMap +
				", statusSet=" + statusSet +
				", movingStatus='" + movingStatus + '\'' +
				", movingTime='" + movingTime + '\'' +
				'}';
	}

}
