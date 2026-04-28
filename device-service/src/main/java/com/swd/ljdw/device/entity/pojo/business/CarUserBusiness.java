package com.swd.ljdw.device.entity.pojo.business;

/**
 * 车辆
 * @author: saiuna
 * @Date: 2020/11/17  14:10
 */
public class CarUserBusiness {
	/** 车辆id */
	private Long carId;
	private Long userId;
	/** 用户账号 */
	private String userName;
	private String name;


	/** 设备名称 */
	private String machineName;

	private String machineTypeName;

	/** imei */
	private String imei;
	private String simNO;
	/** 平台到期时间 */
	private String platformTime;
	/** 用户到期时间 */
	private String serviceTime;

	private String activeTime;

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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public String getMachineTypeName() {
		return machineTypeName;
	}

	public void setMachineTypeName(String machineTypeName) {
		this.machineTypeName = machineTypeName;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getSimNO() {
		return simNO;
	}

	public void setSimNO(String simNO) {
		this.simNO = simNO;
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

	public String getActiveTime() {
		return activeTime;
	}

	public void setActiveTime(String activeTime) {
		this.activeTime = activeTime;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("CarUserBusiness{");
		sb.append("carId=").append(carId);
		sb.append(", userId=").append(userId);
		sb.append(", userName=").append(userName);
		sb.append(", name='").append(name).append('\'');
		sb.append(", machineName='").append(machineName).append('\'');
		sb.append(", machineTypeName='").append(machineTypeName).append('\'');
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", simNO='").append(simNO).append('\'');
		sb.append(", platformTime='").append(platformTime).append('\'');
		sb.append(", serviceTime='").append(serviceTime).append('\'');
		sb.append(", activeTime='").append(activeTime).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
