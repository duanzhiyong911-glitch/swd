package com.swd.ljdw.alarm.entity.po;

import lombok.Data;

/**
 * 消息摘要表
 */
@Data
public class UserMsgDigest {
	private String digestId;
	private String title;
	private String createUTCTime;
	/**1 告警类型 2到期提醒 3:里程保养*/
	private Integer primaryKind;
	/**消息摘要  3-1 前100km ，3-2*/
	private Integer minorKind;
	private Boolean readFlag;
	private Long fkId;
	private Integer fkIdType;
	private String detailId;
	/**扩展数据*/
	private String exData;
}
