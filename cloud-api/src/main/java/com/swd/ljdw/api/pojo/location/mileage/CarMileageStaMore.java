package com.swd.ljdw.api.pojo.location.mileage;

import io.swagger.annotations.ApiModelProperty;

public class CarMileageStaMore {
	@ApiModelProperty(value = "下标")
	private Integer index;
	@ApiModelProperty(value = "开始时间")
	private String startTime;
	@ApiModelProperty(value = "结束时间")
	private String endTime;
	@ApiModelProperty(value = "行驶里程")
	private Long driveMeter;
	@ApiModelProperty(value = "行驶秒数")
	private Long driveSecond;
	@ApiModelProperty(value = "驾驶次数")
	private Integer driveCount;

	public Integer getIndex() {
		return index;
	}

	public void setIndex(Integer index) {
		this.index = index;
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

	public Long getDriveMeter() {
		return driveMeter;
	}

	public void setDriveMeter(Long driveMeter) {
		this.driveMeter = driveMeter;
	}

	public Long getDriveSecond() {
		return driveSecond;
	}

	public void setDriveSecond(Long driveSecond) {
		this.driveSecond = driveSecond;
	}

	public Integer getDriveCount() {
		return driveCount;
	}

	public void setDriveCount(Integer driveCount) {
		this.driveCount = driveCount;
	}

	@Override
	public String toString() {
		return "CarMileageStaMore [index=" + index + ", startTime=" + startTime + ", endTime=" + endTime
				+ ", driveMeter=" + driveMeter + ", driveSecond=" + driveSecond + ", driveCount=" + driveCount + "]";
	}

}
