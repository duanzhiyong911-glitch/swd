package com.swd.ljdw.function.pack.entity.dto.mid;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * 用户车辆平台告警开关
 * @author Leon 
 * 2017年9月13日 下午3:31:46
 */
@Data
@ToString
public class UserCarAlarmSwitchDto implements Comparable<UserCarAlarmSwitchDto>{
	/** 用户类型 */
	@ApiModelProperty(value = "用户类型")
	private Integer userType;
	/** 用户id */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/** 告警类型 */
	@ApiModelProperty(value = "告警类型")
	private Integer type;
	/** 开关 */
	@ApiModelProperty(value = "开关")
	private Boolean isOpen;
	
	/** 邮件开关 */
	@ApiModelProperty(value = "邮件开关")
	private Boolean emailOpen;
	/** 汽车金融开关 */
	@ApiModelProperty(value = "汽车金融开关")
	private Boolean financeOpen;
	/** 国际化名称 */
	@ApiModelProperty(value = "国际化名称")
	private String name;
	
	public UserCarAlarmSwitchDto() {
		super();
	}
	
	public UserCarAlarmSwitchDto(Integer userType, Long userId, Integer type, Boolean isOpen) {
		super();
		this.userType = userType;
		this.userId = userId;
		this.type = type;
		this.isOpen = isOpen;
	}

	public UserCarAlarmSwitchDto(Integer userType, Long userId, Integer type, Boolean isOpen, Boolean emailOpen, Boolean financeOpen, String name) {
		this.userType = userType;
		this.userId = userId;
		this.type = type;
		this.isOpen = isOpen;
		this.emailOpen = emailOpen;
		this.financeOpen = financeOpen;
		this.name = name;
	}

	@Override
	public int compareTo(UserCarAlarmSwitchDto alarmSwitch) {
		return this.getType().compareTo(alarmSwitch.getType());
	}

}
