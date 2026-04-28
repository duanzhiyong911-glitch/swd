package com.swd.ljdw.commons.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆平台告警开关
 * 
 * @author Leon 2017年9月13日 下午3:31:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CarAlarmSwitch {
	/** 车辆id */
	@ApiModelProperty(value = "车辆id")
	private Long carId;
	/** 告警类型 */
	@ApiModelProperty(value = "告警类型")
	private Integer type;
	/** 开关 */
	@ApiModelProperty(value = "开关")
	private Boolean isOpen;
	/** 值 */
	@ApiModelProperty(value = "值")
	private String value;
	
	@ApiModelProperty(value = "更新时间")
	private String updateTime;
	
	public CarAlarmSwitch(Long carId, Integer type, Boolean isOpen, String value) {
		this.carId = carId;
		this.type = type;
		this.isOpen = isOpen;
		this.value = value;
	}
}
