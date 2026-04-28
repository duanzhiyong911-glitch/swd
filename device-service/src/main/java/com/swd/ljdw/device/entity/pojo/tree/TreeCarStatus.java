package com.swd.ljdw.device.entity.pojo.tree;

public class TreeCarStatus{
	/** 车辆id */
	private Long carId;
	/** 车辆imei */
	private String imei;
	/** 用户id */
	private Long userId;
	/** 车辆分组id */
	private Integer carGroupId;
	/** 车牌号 */
	private String carNO;
	/** 设备名称 */
	private String machineName;
	/** 设备类型 */
	private Integer machineType;
	/** 车辆类型 */
	private Integer carType;
	/** 激活时间 */
	private String activeTime;
	/** 服务时间 */
	private String serviceTime;
	/** 平台到期时间 */
	private String platformTime;
	/** 车辆状态 */
	private String serviceState;
	/**是否是无线*/
	private Boolean wireless;
	/**是否绑定电子围栏*/
	private Boolean boundFence;
	
	/** 是否在线 */
	private Integer online;
	/** 定位时间 */
	private String pointTimeStr;
	/** 心跳时间 */
	private String heartTimeStr;
	/** 静止时间 */
	private String staticTimeStr;
	/** 定位时间 */
	private Long pointTime;
	/** 心跳时间 */
	private Long heartTime;
	/** 静止时间 */
	private Long staticTime;
	/** 定位类型 */
	private Integer pointType;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 经度 */
	private Double lonc;
	/** 纬度 */
	private Double latc;
	/** 速度 */
	private Integer speed;
	/** 方向 */
	private Integer dir;
	/** 状态 */
	private String status;
	/** 告警 */
	private String alarm;
	/** 扩展数据 */
	private String exData;
	/** 备注 */
	private String remark;

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getCarGroupId() {
		return carGroupId;
	}

	public void setCarGroupId(Integer carGroupId) {
		this.carGroupId = carGroupId;
	}

	public String getCarNO() {
		return carNO;
	}

	public void setCarNO(String carNO) {
		this.carNO = carNO;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public Integer getMachineType() {
		return machineType;
	}

	public void setMachineType(Integer machineType) {
		this.machineType = machineType;
	}

	public Integer getCarType() {
		return carType;
	}

	public void setCarType(Integer carType) {
		this.carType = carType;
	}

	public String getActiveTime() {
		return activeTime;
	}

	public void setActiveTime(String activeTime) {
		this.activeTime = activeTime;
	}

	public String getServiceTime() {
		return serviceTime;
	}

	public void setServiceTime(String serviceTime) {
		this.serviceTime = serviceTime;
	}

	public String getPlatformTime() {
		return platformTime;
	}

	public void setPlatformTime(String platformTime) {
		this.platformTime = platformTime;
	}

	public String getServiceState() {
		return serviceState;
	}

	public void setServiceState(String serviceState) {
		this.serviceState = serviceState;
	}
	
	public Boolean getWireless() {
		return wireless;
	}

	public void setWireless(Boolean wireless) {
		this.wireless = wireless;
	}
	
	public Boolean getBoundFence() {
		return boundFence;
	}

	public void setBoundFence(Boolean boundFence) {
		this.boundFence = boundFence;
	}

	public Integer getOnline() {
		return online;
	}

	public void setOnline(Integer online) {
		this.online = online;
	}

	public String getPointTimeStr() {
		return pointTimeStr;
	}

	public void setPointTimeStr(String pointTimeStr) {
		this.pointTimeStr = pointTimeStr;
	}

	public String getHeartTimeStr() {
		return heartTimeStr;
	}

	public void setHeartTimeStr(String heartTimeStr) {
		this.heartTimeStr = heartTimeStr;
	}

	public String getStaticTimeStr() {
		return staticTimeStr;
	}

	public void setStaticTimeStr(String staticTimeStr) {
		this.staticTimeStr = staticTimeStr;
	}

	public Long getPointTime() {
		return pointTime;
	}

	public void setPointTime(Long pointTime) {
		this.pointTime = pointTime;
	}

	public Long getHeartTime() {
		return heartTime;
	}

	public void setHeartTime(Long heartTime) {
		this.heartTime = heartTime;
	}

	public Long getStaticTime() {
		return staticTime;
	}

	public void setStaticTime(Long staticTime) {
		this.staticTime = staticTime;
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

	public String getExData() {
		return exData;
	}

	public void setExData(String exData) {
		this.exData = exData;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	@Override
	public String toString() {
		return "TreeCarStatus [carId=" + carId + ", imei=" + imei + ", userId=" + userId + ", carGroupId=" + carGroupId
				+ ", carNO=" + carNO + ", machineName=" + machineName + ", machineType=" + machineType + ", carType="
				+ carType + ", activeTime=" + activeTime + ", serviceTime=" + serviceTime + ", platformTime="
				+ platformTime + ", serviceState=" + serviceState + ", wireless=" + wireless
				+ ", boundFence=" + boundFence + ", online=" + online + ", pointTimeStr=" + pointTimeStr
				+ ", heartTimeStr=" + heartTimeStr + ", staticTimeStr=" + staticTimeStr + ", pointTime=" + pointTime
				+ ", heartTime=" + heartTime + ", staticTime=" + staticTime + ", pointType=" + pointType + ", lon="
				+ lon + ", lat=" + lat + ", lonc=" + lonc + ", latc=" + latc + ", speed=" + speed + ", dir=" + dir
				+ ", status=" + status + ", alarm=" + alarm + ", exData=" + exData + ", remark=" + remark + "]";
	}

}
