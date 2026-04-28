package com.swd.ljdw.api.pojo.alarm;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 车辆告警总计
 * @author Leon 
 * 2017年10月28日 下午4:57:40
 */
public class AlarmGroupByDayVo {
	/** 天 */
	@ApiModelProperty(value = "天")
	private String day;
	/** 告警分类统计 */
	@ApiModelProperty(value = "告警分类统计")
	private List<AlarmCountVo> alarmCounts;

	public AlarmGroupByDayVo() {
		super();
	}

	public AlarmGroupByDayVo(String day, List<AlarmCountVo> alarmCounts) {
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

	public List<AlarmCountVo> getAlarmCounts() {
		return alarmCounts;
	}

	public void setAlarmCounts(List<AlarmCountVo> alarmCounts) {
		this.alarmCounts = alarmCounts;
	}

	@Override
	public String toString() {
		return "AlarmSta [day=" + day + ", alarmCounts=" + alarmCounts + "]";
	}

}
