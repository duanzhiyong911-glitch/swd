package com.swd.ljdw.location.entity.dto.business;

/**
 * 业务报表
 * @author saiuna
 * @Date: 2021/4/14  16:37
 */
public class BussinessDaySta {
	/** 天 */
	private String day;
	/** 开始时间 */
	private String startTime;
	/** 结束时间 */
	private String endTime;
	/** 里程总和 */
	private Double mileage;
	/** 车辆id */
	private Long carId;

	private Long userId;
	private String userName;

	/** 设备名称 */
	private String machineName;
	/** 设备imei */
	private String imei;
	/** 超速次数 */
	private Integer overSpeedCount;
	/** 停车次数 */
	private Integer stopCount;
	/**驾驶时长*/
	private Long drivingTime;
	/**停留时间*/
	private Long stopTime;

	private Double overSpeedValue;
	/**起始位置*/
	private String startAddress;
	/**结束位置*/
	private String endAddress;

	public BussinessDaySta() {
	}

	public BussinessDaySta(String day, Long carId, Long userId, String imei, String machineName) {
		this.day = day;
		this.carId = carId;
		this.userId = userId;
		this.machineName = machineName;
		this.imei = imei;
		this.mileage = 0D;
		this.startAddress = "";
		this.endAddress = "";
		this.stopTime = 0L;
		this.drivingTime = 0L;
	}


    public String getDay() {
		return day;
	}

	public void setDay(String day) {
		this.day = day;
	}

	public Double getMileage() {
		return mileage;
	}

	public void setMileage(Double mileage) {
		this.mileage = mileage;
	}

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

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getOverSpeedCount() {
		return overSpeedCount;
	}

	public void setOverSpeedCount(Integer overSpeedCount) {
		this.overSpeedCount = overSpeedCount;
	}

	public Integer getStopCount() {
		return stopCount;
	}

	public void setStopCount(Integer stopCount) {
		this.stopCount = stopCount;
	}

	public String getStartTime() {
		return startTime;
	}

	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}

	public String getEndTime() {
		return endTime;
	}

	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}

	public Long getDrivingTime() {
		return drivingTime;
	}

	public void setDrivingTime(Long drivingTime) {
		this.drivingTime = drivingTime;
	}

	public Long getStopTime() {
		return stopTime;
	}

	public void setStopTime(Long stopTime) {
		this.stopTime = stopTime;
	}

	public Double getOverSpeedValue() {
		return overSpeedValue;
	}

	public void setOverSpeedValue(Double overSpeedValue) {
		this.overSpeedValue = overSpeedValue;
	}

	public String getStartAddress() {
		return startAddress;
	}

	public void setStartAddress(String startAddress) {
		if (startAddress != null) {
			this.startAddress = startAddress;
		}
	}

	public String getEndAddress() {
		return endAddress;
	}

	public void setEndAddress(String endAddress) {
		if (endAddress != null) {
			this.endAddress = endAddress;
		}
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("BussinessDaySta{");
		sb.append("day='").append(day).append('\'');
		sb.append(", startTime='").append(startTime).append('\'');
		sb.append(", endTime='").append(endTime).append('\'');
		sb.append(", mileage=").append(mileage);
		sb.append(", carId=").append(carId);
		sb.append(", userId=").append(userId);
		sb.append(", userName='").append(userName).append('\'');
		sb.append(", machineName='").append(machineName).append('\'');
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", overSpeedCount=").append(overSpeedCount);
		sb.append(", stopCount=").append(stopCount);
		sb.append(", drivingTime=").append(drivingTime);
		sb.append(", stopTime=").append(stopTime);
		sb.append(", overSpeedValue=").append(overSpeedValue);
		sb.append(", startAddress='").append(startAddress).append('\'');
		sb.append(", endAddress='").append(endAddress).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
