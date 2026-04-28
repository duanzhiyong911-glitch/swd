package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆平台告警开关
 *
 * @author Leon 2017年9月13日 下午3:31:46
 * @version 1.0
 * @since 2022 -11-15 16:37:53
 */
@ApiModel(value="CarAlarmSwitchEditVO", description="告警开关编辑VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarAlarmSwitchEditVO {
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



}
