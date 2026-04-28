package com.swd.ljdw.protocol.protoGM03.entity.request;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.swd.ljdw.protocol.protoGM03.entity.PackageData;


/**
 * 位置信息汇报消息
 *
 */
public class LocationMsg {
	// 告警信息
	// byte[0-3]
	private Integer alarmFlag;
	// byte[4-7] 状态(DWORD(32))
	private Integer statusFlag;
	// byte[8-11] 纬度(DWORD(32))
	private Double latitude;
	// byte[12-15] 经度(DWORD(32))
	private Double longitude;
	// byte[16-17] 高程(WORD(16)) 海拔高度，单位为米（ m）
	private Integer high;
	// byte[18-19] 速度(WORD) 1/10km/h
	private Integer speed;
	// byte[20-21] 方向(WORD) 0-359，正北为 0，顺时针
	private Integer direction;
	// byte[22-x] 时间(BCD[6]) YY-MM-DD-hh-mm-ss
	// GMT+8 时间，本标准中之后涉及的时间均采用此时区
	private Long longTime;

	private String imei;
	
	private Integer locateType;
	
	private Boolean accState;
	
	//	基站信息 MCC	MNC	LAC	CI
	private Integer mcc;
	private Integer mnc;
	private Integer lac;
	private Integer ci;
	
	private Set<Integer> alarmTypes;
	
	private Map<String,String> exData;
	
	private PackageData pkgData;
	
	public LocationMsg() {
		this.alarmTypes = new HashSet<Integer>();
		this.exData = new HashMap<String, String>();
	}

	public Integer getAlarmFlag() {
		return alarmFlag;
	}

	public void setAlarmFlag(Integer alarmFlag) {
		this.alarmFlag = alarmFlag;
	}

	public Integer getStatusFlag() {
		return statusFlag;
	}

	public void setStatusFlag(Integer statusFlag) {
		this.statusFlag = statusFlag;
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

	public Boolean getAccState() {
		return accState;
	}

	public void setAccState(Boolean accState) {
		this.accState = accState;
	}

	public Integer getMcc() {
		return mcc;
	}

	public void setMcc(Integer mcc) {
		this.mcc = mcc;
	}

	public Integer getMnc() {
		return mnc;
	}

	public void setMnc(Integer mnc) {
		this.mnc = mnc;
	}

	public Integer getLac() {
		return lac;
	}

	public void setLac(Integer lac) {
		this.lac = lac;
	}

	public Integer getCi() {
		return ci;
	}

	public void setCi(Integer ci) {
		this.ci = ci;
	}

	public Set<Integer> getAlarmTypes() {
		return alarmTypes;
	}

	public void setAlarmTypes(Set<Integer> alarmTypes) {
		this.alarmTypes = alarmTypes;
	}

	public Integer getLocateType() {
		return locateType;
	}

	public void setLocateType(Integer locateType) {
		this.locateType = locateType;
	}

	public Map<String, String> getExData() {
		return exData;
	}

	public void setExData(Map<String, String> exData) {
		this.exData = exData;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	@Override
	public String toString() {
		return "LocationMsg [alarmFlag=" + alarmFlag + ", statusFlag=" + statusFlag + ", latitude=" + latitude
				+ ", longitude=" + longitude + ", high=" + high + ", speed=" + speed + ", direction=" + direction
				+ ", longTime=" + longTime + ", imei=" + imei + ", locateType=" + locateType
				+ ", accState=" + accState + ", mcc=" + mcc + ", mnc=" + mnc + ", lac=" + lac + ", ci=" + ci
				+ ", alarmTypes=" + alarmTypes + ", exData=" + exData + ", pkgData=" + pkgData + "]";
	}

}
