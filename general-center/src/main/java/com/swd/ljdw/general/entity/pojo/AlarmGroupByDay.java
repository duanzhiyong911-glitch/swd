package com.swd.ljdw.general.entity.pojo;

import java.util.List;

/**
 * 车辆告警总计
 * @author Leon 
 * 2017年10月28日 下午4:57:40
 */
public class AlarmGroupByDay {
	/** 天 */
	private String day;
	/** 告警分类统计 */
	private List<AlarmCount> alarmCounts;
	
	public AlarmGroupByDay() {
		super();
	}
	
	public AlarmGroupByDay(String day, List<AlarmCount> alarmCounts) {
		super();
		this.day = day;
		this.alarmCounts = alarmCounts;
	}

	public String getDay() {
		return day;
	}

	public void setDay(String day) {
		this.day = day;
	}

	public List<AlarmCount> getAlarmCounts() {
		return alarmCounts;
	}

	public void setAlarmCounts(List<AlarmCount> alarmCounts) {
		this.alarmCounts = alarmCounts;
	}

	@Override
	public String toString() {
		return "AlarmSta [day=" + day + ", alarmCounts=" + alarmCounts + "]";
	}

}
