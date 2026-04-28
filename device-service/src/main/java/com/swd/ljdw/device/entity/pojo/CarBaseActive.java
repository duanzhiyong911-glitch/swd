package com.swd.ljdw.device.entity.pojo;

/**
 * 车辆激活信息
 * @author Leon 
 * 2017年8月18日 下午5:48:32
 */
public class CarBaseActive {
	/** 车辆id */
	private Long carId;
	/** 激活时间 */
	private String activeTime;

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public String getActiveTime() {
		return activeTime;
	}

	public void setActiveTime(String activeTime) {
		this.activeTime = activeTime;
	}

	@Override
	public String toString() {
		return "CarBaseActive [carId=" + carId + ", activeTime=" + activeTime + "]";
	}

}
