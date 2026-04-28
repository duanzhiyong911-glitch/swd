package com.swd.ljdw.user.entity.dto.mid;

import com.swd.ljdw.user.entity.dto.mid.CarStatusDto;

/**
 * 车辆树结构
 * @author Leon 
 * 2017年9月12日 下午3:37:04
 */
public class TreeCarDto implements Comparable<TreeCarDto> {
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
	/**是否关注*/
	private Boolean focus;
	/**车辆状态*/
	private CarStatusDto carStatusDto;
	/**是否绑定电子围栏*/
	private Boolean boundFence;

	private Integer status;//是否激活

	//设备类型 ，1普通设备，2视频设备
	private Integer deviceType;


	public Integer getDeviceType() {
		return deviceType;
	}

	public void setDeviceType(Integer deviceType) {
		this.deviceType = deviceType;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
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
	
	public Boolean getFocus() {
		return focus;
	}

	public void setFocus(Boolean focus) {
		this.focus = focus;
	}
	
	public CarStatusDto getCarStatus() {
		return carStatusDto;
	}

	public void setCarStatus(CarStatusDto carStatusDto) {
		this.carStatusDto = carStatusDto;
	}
	
	public Boolean getBoundFence() {
		return boundFence;
	}

	public void setBoundFence(Boolean boundFence) {
		this.boundFence = boundFence;
	}

	@Override
	public String toString() {
		return "TreeCar [carId=" + carId + ", imei=" + imei + ", userId=" + userId + ", carGroupId=" + carGroupId
				+ ", carNO=" + carNO + ", machineName=" + machineName + ", machineType=" + machineType + ", carType="
				+ carType + ", activeTime=" + activeTime + ", serviceTime=" + serviceTime + ", platformTime="
				+ platformTime + ", serviceState=" + serviceState + ", wireless=" + wireless + ", focus=" + focus
				+ ", carStatus=" + carStatusDto + ", boundFence=" + boundFence + "]";
	}

	@Override
	public int compareTo(TreeCarDto tc) {
		if(this.getCarStatus()!=null&&tc.getCarStatus()!=null){
			if(this.getCarStatus().getOnline()==1&&tc.getCarStatus().getOnline()==1){
				return this.getCarStatus().getSpeed().compareTo(tc.getCarStatus().getSpeed());
			}else{
				return this.getCarStatus().getOnline().compareTo(tc.getCarStatus().getOnline());
			}
		}else if(this.getCarStatus()!=null&&tc.getCarStatus()==null){
			return 1;
		}else if(this.getCarStatus()==null&&tc.getCarStatus()==null){
			return 0;
		}
		
		return -1;
	}

}
