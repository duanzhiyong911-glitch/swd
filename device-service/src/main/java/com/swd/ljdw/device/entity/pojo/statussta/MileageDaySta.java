package com.swd.ljdw.device.entity.pojo.statussta;

/**
 * 里程按天分组统计
 * @author Leon 
 * 2017年10月29日 下午2:54:22
 */
public class MileageDaySta {
	/** 天 */
	private String day;
	/** 里程总和 */
	private Integer mileage;
	
	/** 车辆id */
	private Long carId;
	/** 设备名称 */
	private String machineName;
	/** 设备imei */
	private String imei;
	/** 超速次数 */
	private Integer overSpeedCount;
	/** 停车次数 */
	private Integer stopCount;
	/** 总油耗  */
	private Double fuelConsumptionSum;
	/** 超速阀值  */
	private Double overSpeedValue;

	private String userName;

	private String startTime;

	private String endTime;
	
	public MileageDaySta() {
		super();
	}
	
	public MileageDaySta(String day, Integer mileage) {
		super();
		this.day = day;
		this.mileage = mileage;
	}

	public MileageDaySta(String day, String machineName, String imei, Integer mileage,
                         Integer overSpeedCount, Integer stopCount, Double fuelConsumptionSum, Double overSpeedValue) {
		super();
		this.machineName = machineName;
		this.imei = imei;
		this.day = day;
		this.mileage = mileage;
		this.overSpeedCount = overSpeedCount;
		this.stopCount = stopCount;
		this.fuelConsumptionSum = fuelConsumptionSum;
		this.overSpeedValue = overSpeedValue;
	}

	public MileageDaySta(String day, Integer mileage, Integer overSpeedCount, Integer stopCount) {
		super();
		this.day = day;
		this.mileage = mileage;
		this.overSpeedCount = overSpeedCount;
		this.stopCount = stopCount;
	}

    public String getDay() {
		return day;
	}

	public void setDay(String day) {
		this.day = day;
	}

	public Integer getMileage() {
		return mileage;
	}

	public void setMileage(Integer mileage) {
		this.mileage = mileage;
	}

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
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

	public Double getFuelConsumptionSum() {
		return fuelConsumptionSum;
	}

	public void setFuelConsumptionSum(Double fuelConsumptionSum) {
		this.fuelConsumptionSum = fuelConsumptionSum;
	}

	public Double getOverSpeedValue() {
		return overSpeedValue;
	}

	public void setOverSpeedValue(Double overSpeedValue) {
		this.overSpeedValue = overSpeedValue;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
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

	@Override
	public String toString() {
		return "MileageDaySta{" +
				"day='" + day + '\'' +
				", mileage=" + mileage +
				", carId=" + carId +
				", machineName='" + machineName + '\'' +
				", imei='" + imei + '\'' +
				", overSpeedCount=" + overSpeedCount +
				", stopCount=" + stopCount +
				", fuelConsumptionSum=" + fuelConsumptionSum +
				", overSpeedValue=" + overSpeedValue +
				", userName='" + userName + '\'' +
				", startTime='" + startTime + '\'' +
				", endTime='" + endTime + '\'' +
				'}';
	}
}
