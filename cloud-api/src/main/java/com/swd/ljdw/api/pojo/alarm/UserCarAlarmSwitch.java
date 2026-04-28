package com.swd.ljdw.api.pojo.alarm;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户车辆平台告警开关
 * @author Leon 
 * 2017年9月13日 下午3:31:46
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("用户车辆平台告警开关")
public class UserCarAlarmSwitch implements Comparable<UserCarAlarmSwitch>{
	/** 用户类型 */
	@ApiModelProperty(value = "用户类型")
	private Integer fkIdType;
	/** 用户id */
	@ApiModelProperty(value = "用户id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long fkId;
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

	@Override
	public int compareTo(UserCarAlarmSwitch alarmSwitch) {
		return this.getType().compareTo(alarmSwitch.getType());
	}
}
