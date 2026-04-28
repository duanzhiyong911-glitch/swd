package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import com.swd.ljdw.commons.service.FkInfoSource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 消息摘要表
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteUserMsgDigest implements FkInfoSource {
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

	/**
	 * 默认未读
	 */
	public RemoteUserMsgDigest(String createUTCTime, Integer primaryKind, Long fkId, Integer fkIdType) {
		this.createUTCTime = createUTCTime;
		this.primaryKind = primaryKind;
		this.readFlag = Boolean.FALSE;
		this.fkId = fkId;
		this.fkIdType = fkIdType;
	}

}
