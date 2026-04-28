package com.swd.ljdw.alarm.entity.dto.mid;

/**
 * 告警类型和业务id
 * @author Leon 
 * 2018年8月24日 下午2:10:26
 */
public class CarAlarmTypeId {
	/** 告警类型 */
	private Integer alarmType;
	/** 业务id */
	private String id;

	public Integer getAlarmType() {
		return alarmType;
	}

	public void setAlarmType(Integer alarmType) {
		this.alarmType = alarmType;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "CarAlarmTypeId [alarmType=" + alarmType + ", id=" + id + "]";
	}

}
