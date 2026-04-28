package com.swd.ljdw.api.pojo.alarm;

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
public class PushRuleVo {
	/** 推送规则id */
	private Long pushRuleId;
	/** 归属id */
	private Long fkId;
	/** 归属id类型，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id */
	private Integer fkIdType;

	private Integer pushType;

	private Boolean emailFlag;

	private String email;

	private String lang;

	private String createTime;

	private String updateTime;
}
