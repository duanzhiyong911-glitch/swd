package com.swd.ljdw.alarm.entity.po;

import lombok.Data;

@Data
public class UserMsgPushRule {
	private Long ruleId;
	private Long fkId;
	private Integer fkIdType;
	private String mobileNumber;
	/** 分号隔开 */
	private String emailAddress;

	@Deprecated
	private Boolean generatePush;

	/** 逗号竖线隔开如 8,12|14,17 */
	private String pushUTCTimePeriod;
	/** 语言 */
	private String lang;
	/** 是否在网页端显示 */
	private Boolean clientPushFlag;

	/**
	 * 是否接受下级到期提醒
	 */
	private Boolean subExpirePushFlag;

	/**
	 * 是否邮件推送
	 */
	private Boolean emailPushFlag;
}
