package com.swd.ljdw.api.pojo.alarm;

/**
 * 告警按天统计
 * @author Leon 
 * 2017年10月28日 下午4:58:35
 */
public class StaGroupAlarmTypeByCarsVo {
	/** 车辆id */
	private Long carId;
	/** 告警类型 */
	private Integer alarmType;
	/** 告警总数 */
	private Integer alarmCount;
	
	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public Integer getAlarmType() {
		return alarmType;
	}

	public void setAlarmType(Integer alarmType) {
		this.alarmType = alarmType;
	}

	public Integer getAlarmCount() {
		return alarmCount;
	}

	public void setAlarmCount(Integer alarmCount) {
		this.alarmCount = alarmCount;
	}

	@Override
	public String toString() {
		return "AlarmCarSta [carId=" + carId + ", alarmType=" + alarmType + ", alarmCount=" + alarmCount + "]";
	}

}
