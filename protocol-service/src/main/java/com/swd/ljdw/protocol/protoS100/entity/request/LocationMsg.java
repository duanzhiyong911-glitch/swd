/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity.request;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.swd.ljdw.protocol.protoS100.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年5月9日  
 */
public class LocationMsg {
	
	private byte[] pointFlowId;
	
	private Integer cnt;
	
	private long dateTime;
	
	private Integer singal;
	
	private Boolean pointed;
	
	private Double speed;
	
	private Integer dir;
	
	private Integer high;
	
	private Double lon;
	
	private Double lat;
	
	private Integer carStatus;
	
	private Integer alarmCode;
	
	private Integer attDataCnt;
	
	private byte[] cellId;
	
	private String imei;
	
	private PackageData pkg;
	
	private Set<Integer> alarmsSet;
	
	private Map<String, String> exData;
	
	private Set<Integer> statuSet;
	
	public LocationMsg() {
	this.alarmsSet = new HashSet<Integer>();
	this.exData = new HashMap<String, String>();
	this.statuSet = new HashSet<Integer>();
	}
	
	public byte[] getPointFlowId() {
		return pointFlowId;
	}

	public void setPointFlowId(byte[] pointFlowId) {
		this.pointFlowId = pointFlowId;
	}

	public Integer getCnt() {
		return cnt;
	}

	public void setCnt(Integer cnt) {
		this.cnt = cnt;
	}

	public long getDateTime() {
		return dateTime;
	}

	public void setDateTime(long dateTime) {
		this.dateTime = dateTime;
	}

	public Integer getSingal() {
		return singal;
	}

	public void setSingal(Integer singal) {
		this.singal = singal;
	}

	public Double getSpeed() {
		return speed;
	}

	public void setSpeed(Double speed) {
		this.speed = speed;
	}

	public Integer getHigh() {
		return high;
	}

	public void setHigh(Integer high) {
		this.high = high;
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

	public Integer getCarStatus() {
		return carStatus;
	}

	public void setCarStatus(Integer carStatus) {
		this.carStatus = carStatus;
	}

	public byte[] getCellId() {
		return cellId;
	}

	public void setCellId(byte[] cellId) {
		this.cellId = cellId;
	}
	
	public Set<Integer> getAlarmsSet() {
		return alarmsSet;
	}

	public void setAlarmsSet(Set<Integer> alarmsSet) {
		this.alarmsSet = alarmsSet;
	}

	public Map<String, String> getExData() {
		return exData;
	}

	public void setExData(Map<String, String> exData) {
		this.exData = exData;
	}

	public Set<Integer> getStatuSet() {
		return statuSet;
	}

	public void setStatuSet(Set<Integer> statuSet) {
		this.statuSet = statuSet;
	}

	
	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getDir() {
		return dir;
	}

	public void setDir(Integer dir) {
		this.dir = dir;
	}

	public Integer getAlarmCode() {
		return alarmCode;
	}

	public void setAlarmCode(Integer alarmCode) {
		this.alarmCode = alarmCode;
	}

	public Integer getAttDataCnt() {
		return attDataCnt;
	}

	public void setAttDataCnt(Integer attDataCnt) {
		this.attDataCnt = attDataCnt;
	}

	public Boolean getPointed() {
		return pointed;
	}

	public void setPointed(Boolean pointed) {
		this.pointed = pointed;
	}

	public PackageData getPkg() {
		return pkg;
	}

	public void setPkg(PackageData pkg) {
		this.pkg = pkg;
	}

	@Override
	public String toString() {
		return "LocationMsg [pointFlowId=" + Arrays.toString(pointFlowId) + ", cnt=" + cnt + ", dateTime=" + dateTime
				+ ", singal=" + singal + ", pointed=" + pointed + ", speed=" + speed + ", dir=" + dir + ", high=" + high
				+ ", lon=" + lon + ", lat=" + lat + ", carStatus=" + carStatus + ", alarmCode=" + alarmCode
				+ ", attDataCnt=" + attDataCnt + ", cellId=" + Arrays.toString(cellId) + ", imei=" + imei + ", pkg="
				+ pkg + ", alarmsSet=" + alarmsSet + ", exData=" + exData + ", statuSet=" + statuSet + "]";
	}

	

}
