package com.swd.ljdw.alarm.entity.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 告警按天统计
 * @author Leon 
 * 2017年10月28日 下午4:58:35
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AlarmCarStaVo {
	/** 车辆id */
	private Long carId;
	/** 告警类型 */
	private Integer alarmType;
	/** 告警总数 */
	private Integer alarmCount;

	@Override
	public String toString() {
		return "AlarmCarSta [carId=" + carId + ", alarmType=" + alarmType + ", alarmCount=" + alarmCount + "]";
	}

}
