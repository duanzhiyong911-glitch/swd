package com.swd.ljdw.alarm.entity.dto.mid;

import lombok.Data;

/**
 * @description: 报警消息推送用户
 * @author: yanliang
 * @create: 2025-12-17 13:34
 **/
@Data
public class AlarmPushUserDto {

	/**
	 * 报警消息推送用户id
	 */
	private Long userId;

	/**
	 * 报警消息推送用户所属企业id
	 */
	private Long entId;

	/**
	 * 报警消息推送用户类型：1.saas(经销商/服务商/政企/斯沃德管理员) 2.单设备 3.c端用户,实体常量UserConstant
	 */
	private Integer userType;

	/**
	 * 是否推送pc平台报警 true: 推送， false ：不推送
	 */
	private Boolean subAlarm;
}
