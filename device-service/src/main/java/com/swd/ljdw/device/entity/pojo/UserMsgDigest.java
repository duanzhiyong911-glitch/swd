package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

/**
 * 消息摘要表
 */
@Data
public class UserMsgDigest {
	private Long digestId;
	private String title;
	private String createUTCTime;
	/**1 告警类型 2到期提醒 3:里程保养*/
	private Integer primaryKind;
	/**消息摘要  3-1 前100km ，3-2*/
	private Integer minorKind;
	private Boolean readFlag;
	private Long userId;
	private Integer userType;
	private String detailId;
	/**扩展数据*/
	private String exData;

	public UserMsgDigest() {
	}

	/**
	 * 默认未读
	 */
	public UserMsgDigest(String createUTCTime, Integer primaryKind, Long userId, Integer userType) {
		this.createUTCTime = createUTCTime;
		this.primaryKind = primaryKind;
		this.readFlag = Boolean.FALSE;
		this.userId = userId;
		this.userType = userType;
	}
}
