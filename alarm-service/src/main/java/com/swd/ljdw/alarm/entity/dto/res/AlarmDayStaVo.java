package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;

/**
 * 告警按天统计
 * @author Leon 
 * 2017年10月28日 下午4:58:35
 */
public class AlarmDayStaVo {
	/** 天 */
	@ApiModelProperty(value = "天")
	private String day;
	/** 告警类型 */
	@ApiModelProperty(value = "告警类型")
	private Integer alarmType;
	/** 告警总数 */
	@ApiModelProperty(value = "告警总数")
	private Integer alarmCount;

	public AlarmDayStaVo() {
	}

	public AlarmDayStaVo(String day, Integer alarmCount) {
		this.day = day;
		this.alarmCount = alarmCount;
	}
	
	public AlarmDayStaVo(String day, Integer alarmType, Integer alarmCount) {
		this.day = day;
		this.alarmType = alarmType;
		this.alarmCount = alarmCount;
	}

	public String getDay() {
		return day;
	}

	public void setDay(String day) {
		this.day = day;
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
		return "AlarmDaySta [day=" + day + ", alarmType=" + alarmType + ", alarmCount=" + alarmCount + "]";
	}

}
