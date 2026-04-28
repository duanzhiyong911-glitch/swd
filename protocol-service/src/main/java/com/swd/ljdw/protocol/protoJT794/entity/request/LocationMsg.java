package com.swd.ljdw.protocol.protoJT794.entity.request;

import java.util.*;

import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;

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

	private Long mileage;

	private String imei;

	private Integer locateType;
	
	private Set<Integer> alarmSet;
	
	private Map<String,String> exDataMap;
	
	private Set<Integer> statusSet;
	
	private PackageData pkgData;

	private List<WifiInfo> wifiInfoList=new ArrayList<>();

	private String iccid;

	/**mcc*/
	private Integer mcc;
	/**mnc*/
	private Integer mnc;
	/**lac*/
	private Integer lac;
	/**cellID*/
	private Integer cellid;

	/**signal*/
	private Integer signal;

	/**
	 * gps定位  0为未定位  1为已定位
	 * */
	private Integer gpsPosition;

	private Integer chargState;

	/** 原始时间（该时间为解析后时间，不做任何时区处理，用于coumser做自适应时区） */
	private String originalTime;

	/**
	 * 居家状态
	 */
	private Integer homeStatus;

	/**
	 * 运动状态 0静止 1运动
	 */
	private String movingStatus;

	/**
	 * 运动累计时间
	 */
	private String movingTime;
	public LocationMsg() {
		this.alarmSet = new HashSet<Integer>();
		this.exDataMap = new HashMap<String, String>();
		this.statusSet = new HashSet<Integer>();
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

	public Long getMileage() {
		return mileage;
	}

	public void setMileage(Long mileage) {
		this.mileage = mileage;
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

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public List<WifiInfo> getWifiInfoList() {
		return wifiInfoList;
	}

	public void setWifiInfoList(List<WifiInfo> wifiInfoList) {
		this.wifiInfoList = wifiInfoList;
	}

	public String getIccid() {
		return iccid;
	}

	public void setIccid(String iccid) {
		this.iccid = iccid;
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

	public Integer getCellid() {
		return cellid;
	}

	public void setCellid(Integer cellid) {
		this.cellid = cellid;
	}

	public Integer getSignal() {
		return signal;
	}

	public void setSignal(Integer signal) {
		this.signal = signal;
	}

	public Integer getGpsPosition() {
		return gpsPosition;
	}

	public void setGpsPosition(Integer gpsPosition) {
		this.gpsPosition = gpsPosition;
	}

	public Integer getChargState() {
		return chargState;
	}

	public void setChargState(Integer chargState) {
		this.chargState = chargState;
	}

	public String getOriginalTime() {
		return originalTime;
	}

	public void setOriginalTime(String originalTime) {
		this.originalTime = originalTime;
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

	public Integer getHomeStatus() {
		return homeStatus;
	}

	public void setHomeStatus(Integer homeStatus) {
		this.homeStatus = homeStatus;
	}
	@Override
	public String toString() {
		return "LocationMsg [alarmFlag=" + alarmFlag + ", statusFlag=" + statusFlag + ", latitude=" + latitude
				+ ", longitude=" + longitude + ", high=" + high + ", speed=" + speed + ", direction=" + direction
				+ ", longTime=" + longTime + ", mileage=" + mileage + ", imei=" + imei + ", locateType=" + locateType
				+ ", alarmSet=" + alarmSet + ", exDataMap=" + exDataMap + ", statusSet=" + statusSet + ", pkgData=" + pkgData
				+ ", mcc=" + mcc + ", mnc=" + mnc + ", lac=" + lac + ", cellid=" + cellid + "]";
	}

}
