package com.swd.ljdw.device.entity.pojo;

import java.io.Serializable;

/**
 * 邮箱推送规则
 * 
 * @author saiuna
 * @date 2021-04-26 15:54:22
 */
public class PushRule implements Serializable {

	private static final long serialVersionUID = -8434712678139872988L;
	/**
	 * pk
	 */
	private Long pushRuleId;
	/**
	 * 用户编号
	 */
	private Long userId;
	/**
	 * 用户类型
	 */
	private Integer userType;
	/**
	 * 推送类型： 2: 到期提醒 3： 里程保养
	 */
	private Integer pushType;
	/**
	 * 邮箱是否推送 1 推送 0：不推送, 
	 */
	private Boolean emailFlag;
	/**
	 * 邮箱~大小看后续需求
	 */
	private String email;
	/**
	 * 语言
	 */
	private String lang;

	private String createTime;
	private String updateTime;



	public PushRule() {
	}

	public Long getPushRuleId() {
		return pushRuleId;
	}

	public void setPushRuleId(Long pushRuleId) {
		this.pushRuleId = pushRuleId;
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

	public Integer getPushType() {
		return pushType;
	}

	public void setPushType(Integer pushType) {
		this.pushType = pushType;
	}

	public Boolean getEmailFlag() {
		return emailFlag;
	}

	public void setEmailFlag(Boolean emailFlag) {
		this.emailFlag = emailFlag;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("PushRule{");
		sb.append("pushRuleId=").append(pushRuleId);
		sb.append(", userId=").append(userId);
		sb.append(", userType=").append(userType);
		sb.append(", pushType=").append(pushType);
		sb.append(", emailFlag=").append(emailFlag);
		sb.append(", email='").append(email).append('\'');
		sb.append(", lang='").append(lang).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
