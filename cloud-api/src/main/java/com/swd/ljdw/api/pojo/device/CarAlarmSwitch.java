package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 车辆平台告警开关
 * 
 * @author Leon 2017年9月13日 下午3:31:46
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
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
	public CarAlarmSwitch(Integer type, Boolean isOpen, String value) {
		this.type = type;
		this.isOpen = isOpen;
		this.value = value;
	}

}
