package com.swd.ljdw.device.entity.pojo;

/**
 * 分组统计
 * @author Leon 
 * 2018年12月6日 上午9:52:30
 */
public class CarGroupCount {
	/** 分组id */
	private Integer carGroupId;
	/** 分组内车辆数量 */
	private Integer carCount;

	public Integer getCarGroupId() {
		return carGroupId;
	}

	public void setCarGroupId(Integer carGroupId) {
		this.carGroupId = carGroupId;
	}

	public Integer getCarCount() {
		return carCount;
	}

	public void setCarCount(Integer carCount) {
		this.carCount = carCount;
	}

	@Override
	public String toString() {
		return "CarGroupCount [carGroupId=" + carGroupId + ", carCount=" + carCount + "]";
	}

}
