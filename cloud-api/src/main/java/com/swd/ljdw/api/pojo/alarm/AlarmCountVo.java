package com.swd.ljdw.api.pojo.alarm;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 告警统计
 * @author Leon 
 * 2017年10月28日 下午4:58:35
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlarmCountVo {
	/** 告警类型 */
	@ApiModelProperty(value = "告警类型")
	private Integer alarmType;
	/** 告警总数 */
	@ApiModelProperty(value = "告警总数")
	private Integer alarmCount;

}
