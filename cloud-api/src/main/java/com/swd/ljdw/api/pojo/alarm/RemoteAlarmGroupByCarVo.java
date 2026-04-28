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
public class RemoteAlarmGroupByCarVo {
	/** 车辆id */
	private Long carId;
	/** 设备名称 */
	private String machineName;
	/** 告警分类统计 */
	private List<AlarmCountVo> alarmCounts;

}
