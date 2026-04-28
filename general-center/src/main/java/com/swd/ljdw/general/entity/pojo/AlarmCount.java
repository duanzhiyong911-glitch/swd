package com.swd.ljdw.general.entity.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 告警统计
 * @author Leon 
 * 2017年10月28日 下午4:58:35
 */

@Data
@Schema (name = "AlarmCount", description = "告警统计")
public class AlarmCount {

	/** 告警类型 */
	@Schema (description = "告警类型", example = "1", type = "Integer")
	private Integer alarmType;

	/** 告警总数 */
	@Schema (description = "告警总数", example = "1", type = "Integer")
	private Integer alarmCount;
	
	public AlarmCount() {
		super();
	}
	
	public AlarmCount(Integer alarmType, Integer alarmCount) {
		super();
		this.alarmType = alarmType;
		this.alarmCount = alarmCount;
	}

	public void setAlarmType(Integer alarmType) {
		this.alarmType = alarmType;
	}

	public void setAlarmCount(Integer alarmCount) {
		this.alarmCount = alarmCount;
	}

	@Override
	public String toString() {
		return "AlarmCount [alarmType=" + alarmType + ", alarmCount=" + alarmCount + "]";
	}

}
