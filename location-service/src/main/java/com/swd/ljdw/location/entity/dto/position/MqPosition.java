package com.swd.ljdw.location.entity.dto.position;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.*;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class MqPosition {
	/** imei */
	private String imei;
	/** 最后交互时间 */
	private String dataDt;
	/** 定位时间 */
	private String pointDt;
	/** UTC毫秒 */
	private Long longTime;
	/** 定位方式 */
	private Integer pointType;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 海拔高度 */
	private Integer altitude;
	/** 速度 */
	private Integer speed;
	/** 方向 */
	private Integer dir;
	/** 状态 */
	private String status;
	/** 告警 */
	private String alarm;
	/** 停止时间 */
	private Integer stopTime;
	/** 是否是停车点 */
	private Boolean isStop;
	/** 里程 */
	private Integer signalMile;
	/** 是否定位*/
	private Boolean isPointed;

	private String statFlag;

	private Set<Integer> alarmSet = new HashSet<>();

	private Map<String, String> exDataMap = new HashMap<>();

	/**
	 * LBS信息
	 */
	private LbsInfo lbsInfo;

	/**
	 * WIFI信息
	 */
	private List<WifiInfo> wifiInfoList = new ArrayList<>();

	/** 蓝牙信息 */
	private List<BluetoothInfo> bluetoothInfoList = new ArrayList<>();

	/** 扩展字段 */
	private String exData;

	private Integer priority;

	private Integer satellites;

	private Integer event;

	private Map<String, Object> attributes;

	private PositionLatitude positionLatitude;

	private Integer calculateType;

	public Integer getCalculateType() {
		return calculateType;
	}

	public void setCalculateType(Integer calculateType) {
		this.calculateType = calculateType;
	}

	public PositionLatitude getPositionLatitude() {
		return positionLatitude;
	}

	public void setPositionLatitude(PositionLatitude positionLatitude) {
		this.positionLatitude = positionLatitude;
	}

	public Integer getEvent() {
		return event;
	}

	public void setEvent(Integer event) {
		this.event = event;
	}

	public Integer getSatellites() {
		return satellites;
	}

	public void setSatellites(Integer satellites) {
		this.satellites = satellites;
	}

	public Integer getPriority() {
		return priority;
	}

	public void setPriority(Integer priority) {
		this.priority = priority;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getDataDt() {
		return dataDt;
	}

	public void setDataDt(String dataDt) {
		this.dataDt = dataDt;
	}

	public String getPointDt() {
		return pointDt;
	}

	public void setPointDt(String pointDt) {
		this.pointDt = pointDt;
	}

	public Integer getPointType() {
		return pointType;
	}

	public void setPointType(Integer pointType) {
		this.pointType = pointType;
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

	public Integer getAltitude() {
		return altitude;
	}

	public void setAltitude(Integer altitude) {
		this.altitude = altitude;
	}

	public Integer getSpeed() {
		return speed;
	}

	public void setSpeed(Integer speed) {
		this.speed = speed;
	}

	public Integer getDir() {
		return dir;
	}

	public void setDir(Integer dir) {
		this.dir = dir;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getAlarm() {
		return alarm;
	}

	public void setAlarm(String alarm) {
		this.alarm = alarm;
	}

	public Boolean getIsStop() {
		return isStop;
	}

	public void setIsStop(Boolean isStop) {
		this.isStop = isStop;
	}

	public Integer getStopTime() {
		return stopTime;
	}

	public Integer getSignalMile() {
		return signalMile;
	}

	public void setSignalMile(Integer signalMile) {
		this.signalMile = signalMile;
	}

	public void setStopTime(Integer stopTime) {
		this.stopTime = stopTime;
	}

	public String getExData() {
		return exData;
	}

	public void setExData(String exData) {
		this.exData = exData;
	}


	public String getStatFlag() {
		return statFlag;
	}

	public void setStatFlag(String statFlag) {
		this.statFlag = statFlag;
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

	public Long getLongTime() {
		return longTime;
	}

	public void setLongTime(Long longTime) {
		this.longTime = longTime;
	}

	public Boolean getIsPointed() {
		return isPointed;
	}

	public void setIsPointed(Boolean isPointed) {
		this.isPointed = isPointed;
	}

	public LbsInfo getLbsInfo() {
		return lbsInfo;
	}

	public void setLbsInfo(LbsInfo lbsInfo) {
		this.lbsInfo = lbsInfo;
	}

	public List<WifiInfo> getWifiInfoList() {
		return wifiInfoList;
	}

	public void setWifiInfoList(List<WifiInfo> wifiInfoList) {
		this.wifiInfoList = wifiInfoList;
	}

	public List<BluetoothInfo> getBluetoothInfoList() {
		return bluetoothInfoList;
	}

	public void setBluetoothInfoList(List<BluetoothInfo> bluetoothInfoList) {
		this.bluetoothInfoList = bluetoothInfoList;
	}

	public void addStatus(String newStatus) {
		this.status = StringUtils.isEmpty(this.status)
				? newStatus
				: this.status + ":" + newStatus;
	}

	@Override
	public String toString() {
		return "Position [imei=" + imei + ", dataDt=" + dataDt + ", pointDt=" + pointDt + ", longTime=" + longTime
				+ ", pointType=" + pointType + ", lon=" + lon + ", lat=" + lat + ", altitude=" + altitude + ", speed="
				+ speed + ", dir=" + dir + ", status=" + status + ", alarm=" + alarm + ", stopTime=" + stopTime
				+ ", isStop=" + isStop + ", signalMile=" + signalMile + ", isPointed=" + isPointed + ", statFlag="
				+ statFlag + ", alarmSet=" + alarmSet + ", exDataMap=" + exDataMap + ", lbsInfo=" + lbsInfo +
				", wifiInfoList=" + JSON.toJSONString(wifiInfoList) + ", bluetoothInfoList=" + JSON.toJSONString(bluetoothInfoList) + "]";
	}

}
