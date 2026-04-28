/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.entity.request;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.swd.ljdw.protocol.protoKKS.entity.PackageData;

/**定位信息
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
public class LocationMsg {
	
	/**日期*/
	private Long dateTime;
	/**纬度*/
	private Double lat;
	/**经度*/
	private Double lon;
	/**速度*/
	private Integer speed;
	/**方向*/
	private Integer direction;
	/**状态*/
	private Boolean pointed;
	private Integer acc;
	
	private Integer statusType;
	/**终端报警信息*/
	private Set<Integer> alarmTypes;
	/**额外字段*/
	private Map<String, String> exData;
	/**状态字段*/
	private Set<Integer> statusCode;
	/**imei*/
	private String imei;
	private PackageData packageData;
	
	public LocationMsg() {
		this.alarmTypes = new HashSet<Integer>();
		this.exData = new HashMap<String, String>();
		this.statusCode = new HashSet<Integer>();
	}
	public Long getDateTime() {
		return dateTime;
	}
	public void setDateTime(Long dateTime) {
		this.dateTime = dateTime;
	}
	public Double getLat() {
		return lat;
	}
	public void setLat(Double lat) {
		this.lat = lat;
	}
	public Double getLon() {
		return lon;
	}
	public void setLon(Double lon) {
		this.lon = lon;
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
	public Boolean getPointed() {
		return pointed;
	}
	public void setPointed(Boolean pointed) {
		this.pointed = pointed;
	}
	public Integer getAcc() {
		return acc;
	}
	public void setAcc(Integer acc) {
		this.acc = acc;
	}
	public Set<Integer> getAlarmTypes() {
		return alarmTypes;
	}
	public void setAlarmTypes(Set<Integer> alarmTypes) {
		this.alarmTypes = alarmTypes;
	}
	public Map<String, String> getExData() {
		return exData;
	}
	public void setExData(Map<String, String> exData) {
		this.exData = exData;
	}
	public String getImei() {
		return imei;
	}
	public void setImei(String imei) {
		this.imei = imei;
	}
	public PackageData getPackageData() {
		return packageData;
	}
	public void setPackageData(PackageData packageData) {
		this.packageData = packageData;
	}
	public Set<Integer> getStatusCode() {
		return statusCode;
	}
	public void setStatusCode(Set<Integer> statusCode) {
		this.statusCode = statusCode;
	}
	public Integer getStatusType() {
		return statusType;
	}
	public void setStatusType(Integer statusType) {
		this.statusType = statusType;
	}
	@Override
	public String toString() {
		return "LocationMsg [dateTime=" + dateTime + ", lat=" + lat + ", lon=" + lon + ", speed=" + speed
				+ ", direction=" + direction + ", pointed=" + pointed + ", acc=" + acc + ", statusType=" + statusType
				+ ", alarmTypes=" + alarmTypes + ", exData=" + exData + ", statusCode=" + statusCode + ", imei=" + imei
				+ ", packageData=" + packageData + "]";
	}
	
}
