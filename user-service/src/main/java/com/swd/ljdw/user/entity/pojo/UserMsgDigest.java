package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 消息摘要表
 */
@Data
@ToString
@NoArgsConstructor
public class UserMsgDigest {
	@ApiModelProperty(value = "消息ID")
	private String digestId;
	@ApiModelProperty(value = "标题")
	private String title;
	@ApiModelProperty(value = "创建时间")
	private String createUTCTime;
	/**1 告警类型 2到期提醒 3:里程保养*/
	@ApiModelProperty(value = "1 告警类型 2到期提醒 3:里程保养")
	private Integer primaryKind;
	/**消息摘要  3-1 前100km ，3-2*/
	@ApiModelProperty(value = "消息摘要  3-1 前100km ，3-2")
	private Integer minorKind;
	@ApiModelProperty(value = "是否已读")
	private Boolean readFlag;
	@ApiModelProperty(value = "对象ID")
	private Long fkId;
	@ApiModelProperty(value = "对象类型")
	private Integer fkIdType;
	@ApiModelProperty(value = "消息详情ID")
	private String detailId;
	/**扩展数据*/
	@ApiModelProperty(value = "扩展数据")
	private String exData;

	/**
	 * 默认未读
	 */
	public UserMsgDigest(String createUTCTime, Integer primaryKind, Long fkId, Integer fkIdType) {
		this.createUTCTime = createUTCTime;
		this.primaryKind = primaryKind;
		this.readFlag = Boolean.FALSE;
		this.fkId = fkId;
		this.fkIdType = fkIdType;
	}

}
