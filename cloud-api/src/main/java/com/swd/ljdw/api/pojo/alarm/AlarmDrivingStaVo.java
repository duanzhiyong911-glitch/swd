package com.swd.ljdw.api.pojo.alarm;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

/**
 * 驾驶行为告警sta
 */
public class AlarmDrivingStaVo {
	@JsonSerialize(using = ToStringSerializer.class)
	private Long carId;
	private String imei;
	/**所属用户*/
	private String userName;
	private String machineName;
	/** 告警类型 */
	private Integer alarmType;
	/**急加速数量*/
	private Integer accelerationCount;
	/** 急减速次数 */
	private Integer slowdownCount;
	/**急转弯数量*/
	private Integer sharpturnCount;

	public AlarmDrivingStaVo() {
	}

	public AlarmDrivingStaVo(Integer accelerationCount, Integer slowdownCount, Integer sharpturnCount) {
		this.accelerationCount = accelerationCount;
		this.slowdownCount = slowdownCount;
		this.sharpturnCount = sharpturnCount;
	}

	public AlarmDrivingStaVo(Long carId, Integer accelerationCount, Integer slowdownCount, Integer sharpturnCount) {
		this.carId = carId;
		this.userName = "";
		this.accelerationCount = accelerationCount;
		this.slowdownCount = slowdownCount;
		this.sharpturnCount = sharpturnCount;
	}

	public AlarmDrivingStaVo(Long carId, String imei, String userName, String machineName, Integer accelerationCount, Integer slowdownCount, Integer sharpturnCount) {
		this.carId = carId;
		this.imei = imei;
		this.userName = userName;
		this.machineName = machineName;
		this.accelerationCount = accelerationCount;
		this.slowdownCount = slowdownCount;
		this.sharpturnCount = sharpturnCount;
	}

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

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Integer getAlarmType() {
		return alarmType;
	}

	public void setAlarmType(Integer alarmType) {
		this.alarmType = alarmType;
	}

	public Integer getAccelerationCount() {
		return accelerationCount;
	}

	public void setAccelerationCount(Integer accelerationCount) {
		this.accelerationCount = accelerationCount;
	}

	public Integer getSlowdownCount() {
		return slowdownCount;
	}

	public void setSlowdownCount(Integer slowdownCount) {
		this.slowdownCount = slowdownCount;
	}

	public Integer getSharpturnCount() {
		return sharpturnCount;
	}

	public void setSharpturnCount(Integer sharpturnCount) {
		this.sharpturnCount = sharpturnCount;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("AlarmDrivingSta{");
		sb.append("carId=").append(carId);
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", userName='").append(userName).append('\'');
		sb.append(", alarmType=").append(alarmType);
		sb.append(", accelerationCount=").append(accelerationCount);
		sb.append(", slowdownCount=").append(slowdownCount);
		sb.append(", sharpturnCount=").append(sharpturnCount);
		sb.append('}');
		return sb.toString();
	}
}
