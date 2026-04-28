package com.swd.ljdw.device.entity.pojo.positionSta;

public class PositionStatistic {
	Long totalMileage;
	
	Long totalDriveTime;

	public PositionStatistic() {
		
	}
	
	public PositionStatistic(Long totalMileage, Long totalDriveTime) {
		this.totalMileage = totalMileage;
		this.totalDriveTime = totalDriveTime;
	}

	public Long getTotalMileage() {
		return totalMileage;
	}

	public void setTotalMileage(Long totalMileage) {
		this.totalMileage = totalMileage;
	}

	public Long getTotalDriveTime() {
		return totalDriveTime;
	}

	public void setTotalDriveTime(Long totalDriveTime) {
		this.totalDriveTime = totalDriveTime;
	}

	@Override
	public String toString() {
		return "PositionStatistic [totalMileage=" + totalMileage + ", totalDriveTime=" + totalDriveTime + "]";
	}
}