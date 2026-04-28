package com.swd.ljdw.user.entity.pojo;

/**
 * 车辆告警类型
 * @author Leon 
 * 2017年10月22日 下午3:12:59
 */
public class CarAlarmType implements Comparable<CarAlarmType>{
	/** 告警类型 */
	private Integer type;
	/** 告警名称 */
	private String name;
	/** 开关 */
	private Boolean isOpen;
	
	public CarAlarmType() {
		super();
	}
	
	public CarAlarmType(Integer type, String name, Boolean isOpen) {
		super();
		this.type = type;
		this.name = name;
		this.isOpen = isOpen;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public Boolean getIsOpen() {
		return isOpen;
	}

	public void setIsOpen(Boolean isOpen) {
		this.isOpen = isOpen;
	}

	@Override
	public String toString() {
		return "CarAlarmType [type=" + type + ", name=" + name + ", isOpen=" + isOpen + "]";
	}

	@Override
	public int compareTo(CarAlarmType carAlarmType) {
		return this.getType().compareTo(carAlarmType.getType());
	}

}
