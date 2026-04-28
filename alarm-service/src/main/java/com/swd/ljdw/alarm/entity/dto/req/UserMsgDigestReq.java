package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.alarm.entity.dto.res.OldBaseReqVO;
import io.swagger.annotations.ApiModelProperty;

/**
 * 消息摘要表
 */
public class UserMsgDigestReq extends OldBaseReqVO {
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private String createUTCTime;

	/**
	 * 主要种类，1 告警类型 2到期提醒 3:里程保养
	 */
	@ApiModelProperty(value = "主要种类，1 告警类型 2到期提醒 3:里程保养")
	private Integer primaryKind;

	/**
	 * 次要种类，消息摘要  3-1 前100km ，3-2
	 */
	@ApiModelProperty(value = "次要种类，消息摘要  3-1 前100km ，3-2")
	private Integer minorKind;

	/**
	 * 是否已读标志
	 */
	@ApiModelProperty(value = "是否已读标志")
	private Boolean readFlag;

	/**
	 * 用户编号
	 */
	@ApiModelProperty(value = "用户编号")
	private Long userId;

	/**
	 * 用户类型
	 */
	@ApiModelProperty(value = "用户类型")
	private Integer userType;

	/**
	 * 临时类型，兼容APP和pc 的差异 ， （默认）app = 1,  pc 为2
	 */
	@ApiModelProperty(value = "临时类型，兼容APP和pc 的差异 ， （默认）app = 1,  pc 为2")
	private Integer tempType;


	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCreateUTCTime() {
		return createUTCTime;
	}

	public void setCreateUTCTime(String createUTCTime) {
		this.createUTCTime = createUTCTime;
	}

	public Integer getPrimaryKind() {
		return primaryKind;
	}

	public void setPrimaryKind(Integer primaryKind) {
		this.primaryKind = primaryKind;
	}

	public Integer getMinorKind() {
		return minorKind;
	}

	public void setMinorKind(Integer minorKind) {
		this.minorKind = minorKind;
	}

	public Boolean getReadFlag() {
		return readFlag;
	}

	public void setReadFlag(Boolean readFlag) {
		this.readFlag = readFlag;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Integer getTempType() {
		if (tempType == null) {
			return 1;
		}
		return tempType == null ? 1 : tempType;
	}

	public void setTempType(Integer tempType) {
		this.tempType = tempType;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("UserMsgDigestReq{");
		sb.append("title='").append(title).append('\'');
		sb.append(", createUTCTime='").append(createUTCTime).append('\'');
		sb.append(", primaryKind=").append(primaryKind);
		sb.append(", minorKind=").append(minorKind);
		sb.append(", readFlag=").append(readFlag);
		sb.append(", userId=").append(userId);
		sb.append(", userType=").append(userType);
		sb.append(", tempType=").append(tempType);
		sb.append('}');
		return sb.toString();

	}
}
