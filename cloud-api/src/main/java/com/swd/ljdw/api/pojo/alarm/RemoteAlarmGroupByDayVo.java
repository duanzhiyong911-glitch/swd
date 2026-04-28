package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 车辆告警总计
 * @author Leon 
 * 2017年10月28日 下午4:57:40
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteAlarmGroupByDayVo {
	/** 天 */
	private String day;
	/** 告警分类统计 */
	private List<AlarmCountVo> alarmCounts;

}
