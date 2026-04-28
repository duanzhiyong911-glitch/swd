package com.swd.ljdw.alarm.entity.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 邮箱推送规则
 * 
 * @author saiuna
 * @date 2021-04-26 15:54:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PushRuleDto {
	/** 推送规则id */
	private Long pushRuleId;
	/** 用户id */
	private Long userId;
	/** 用户类型 */
	private Integer userType;

	private Integer pushType;

	private Boolean emailFlag;

	private String email;

	private String lang;

	private String createTime;

	private String updateTime;
}
