package com.swd.ljdw.api.pojo.device.api;

import io.swagger.annotations.ApiModelProperty;

/**
 * 车辆平台告警开关
 * 
 * @author Leon 2017年9月13日 下午3:31:46
 */
public class CarAlarmSwitchDto {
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

	public CarAlarmSwitchDto() {
	}

	public CarAlarmSwitchDto(Long carId, Integer type, Boolean isOpen, String value) {
		this.carId = carId;
		this.type = type;
		this.isOpen = isOpen;
		this.value = value;
	}

	public CarAlarmSwitchDto(Integer type, Boolean isOpen, String value) {
		this.type = type;
		this.isOpen = isOpen;
		this.value = value;
	}

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Boolean getIsOpen() {
		return isOpen;
	}

	public void setIsOpen(Boolean isOpen) {
		this.isOpen = isOpen;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return "CarAlarmSwitch [carId=" + carId + ", type=" + type + ", isOpen=" + isOpen + ", value=" + value + "]";
	}

}
