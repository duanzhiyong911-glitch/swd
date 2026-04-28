package com.swd.ljdw.alarm.entity.dto.res;

/**
 * 车辆告警
 * @author Leon 
 * 2017年8月18日 下午5:48:32
 */
public class CarMachineAlarmVo {
	/** 车辆id */
	private Long carId;
	/** 用户id */
	private Long userId;
	/** 代理商名称 */
	private String userName;
	/** 设备类型 */
	private Integer machineType;
	/** imei */
	private String imei;
	/** 车牌号 */
	private String carNO;
	/** 设备名称 */
	private String machineName;
	/** 告警类型 */
	private Integer alarmType;
	/** 告警时间 */
	private String alarmTime;
	/** 定位时间 */
	private String pointTime;
	/** 速度 */
	private Integer speed;
	/** 方向 */
	private Integer dir;
	/** 定位方式 */
	private Integer pointType;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 备注 */
	private String remark;

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Integer getMachineType() {
		return machineType;
	}

	public void setMachineType(Integer machineType) {
		this.machineType = machineType;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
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

	public Integer getAlarmType() {
		return alarmType;
	}

	public void setAlarmType(Integer alarmType) {
		this.alarmType = alarmType;
	}

	public String getAlarmTime() {
		return alarmTime;
	}

	public void setAlarmTime(String alarmTime) {
		this.alarmTime = alarmTime;
	}

	public String getPointTime() {
		return pointTime;
	}

	public void setPointTime(String pointTime) {
		this.pointTime = pointTime;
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

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	@Override
	public String toString() {
		return "CarMachineAlarm [carId=" + carId + ", userId=" + userId + ", userName=" + userName + ", machineType=" + machineType + ", imei=" + imei + ", carNO=" + carNO + ", machineName=" + machineName + ", alarmType=" + alarmType + ", alarmTime="
				+ alarmTime + ", pointTime=" + pointTime + ", speed=" + speed + ", dir=" + dir + ", pointType=" + pointType + ", lon=" + lon + ", lat=" + lat + ", remark=" + remark + "]";
	}

}
