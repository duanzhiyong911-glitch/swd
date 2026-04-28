package com.swd.ljdw.alarm.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆告警类型
 * @author Leon
 * 2017年10月22日 下午3:12:59
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarAlarmType {
	/** 告警类型 */
	private Integer type;
	/** 告警名称 */
	private String name;
	/** 开关 */
	private Boolean isOpen;
	/**
	 * 开发是否默认开启
	 */
	private Boolean defaultOpen;
}
