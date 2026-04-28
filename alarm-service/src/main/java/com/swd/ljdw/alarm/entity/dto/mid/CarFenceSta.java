package com.swd.ljdw.alarm.entity.dto.mid;

/**
 * 车辆电子围栏绑定车辆统计
 * @author Leon 
 * 2018年8月8日 下午9:44:36
 */
public class CarFenceSta {
	/**车辆电子围栏id*/
	private Long carFenceId;
	/**绑定车辆数*/
	private Integer carNum;

	public Long getCarFenceId() {
		return carFenceId;
	}

	public void setCarFenceId(Long carFenceId) {
		this.carFenceId = carFenceId;
	}

	public Integer getCarNum() {
		return carNum;
	}

	public void setCarNum(Integer carNum) {
		this.carNum = carNum;
	}

	@Override
	public String toString() {
		return "CarFenceSta [carFenceId=" + carFenceId + ", carNum=" + carNum + "]";
	}

}
