package com.swd.ljdw.device.entity.pojo.vo;

/**
 * 车辆
 * @author: saiuna
 * @Date: 2020/11/17  14:10
 */
public class CarBaseVo {
	/** 车辆id */
	private Long carId;
	/** 用户id */
	private Long userId;
	/** 平台到期时间 */
	private String platformTime;
	/** 用户到期时间 */
	private String serviceTime;

	/** 设备名称 */
	private String machineName;

	/** imei */
	private String imei;

	private Long expireDay;

	private String name;

//	private String activeTime;
//
//	private Integer machineType;
//
//	private Integer serviceState;
//
//	/**业务字段： 是否绑定围栏*/
//	private Boolean boundFlag;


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

	public String getPlatformTime() {
		return platformTime;
	}

	public void setPlatformTime(String platformTime) {
		this.platformTime = platformTime;
	}

	public String getServiceTime() {
		return serviceTime;
	}

	public void setServiceTime(String serviceTime) {
		this.serviceTime = serviceTime;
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

	public Long getExpireDay() {
		return expireDay;
	}

	public void setExpireDay(Long expireDay) {
		this.expireDay = expireDay;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("CarBaseVo{");
		sb.append("carId=").append(carId);
		sb.append(", userId=").append(userId);
		sb.append(", platformTime='").append(platformTime).append('\'');
		sb.append(", serviceTime='").append(serviceTime).append('\'');
		sb.append(", machineName='").append(machineName).append('\'');
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", expireDay=").append(expireDay);
		sb.append('}');
		return sb.toString();
	}
}
