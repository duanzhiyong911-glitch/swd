package com.swd.ljdw.alarm.entity.dto.res;

/**
 * 告警统计
 * @author Leon 
 * 2017年10月28日 下午4:58:35
 */
public class AlarmCarCountVo {

	private Long carId;
	/** 设备名称 */
	private String machineName;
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

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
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
}
