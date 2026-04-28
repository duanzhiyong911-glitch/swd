package com.swd.ljdw.alarm.entity.dto.mq;

/**
 * 用户消息
 * @author Leon 
 * 2017年10月14日 下午5:49:00
 */
public class UserMsgPushDto {
	/** 消息id */
	private String msgId;
	/** 用户类型 */
	private Integer userType;
	/** 用户id */
	private Long userId;
	/** 车辆id */
	private Long carId;
	/** 设备名称 */
	private String machineName;
	/** 消息类型 */
	private Integer msgType;
	/** 消息时间 */
	private String msgTime;
	/** 标题 */
	private String title;
	/** 内容 */
	private String content;
	/** 扩展字段 */
	private String extData;
	/** 备注 */
	private String remark;
	/** 备注 */
	private Boolean isRead;
	
	private Integer pushMsgType;
	
	private Integer state;

	public String getMsgId() {
		return msgId;
	}

	public void setMsgId(String msgId) {
		this.msgId = msgId;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public Integer getMsgType() {
		return msgType;
	}

	public void setMsgType(Integer msgType) {
		this.msgType = msgType;
	}

	public String getMsgTime() {
		return msgTime;
	}

	public void setMsgTime(String msgTime) {
		this.msgTime = msgTime;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getExtData() {
		return extData;
	}

	public void setExtData(String extData) {
		this.extData = extData;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	public Boolean getIsRead() {
		return isRead;
	}

	public void setIsRead(Boolean isRead) {
		this.isRead = isRead;
	}

	public Integer getPushMsgType() {
		return pushMsgType;
	}

	public void setPushMsgType(Integer pushMsgType) {
		this.pushMsgType = pushMsgType;
	}

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	@Override
	public String toString() {
		return "UserMsg [msgId=" + msgId + ", userType=" + userType + ", userId=" + userId + ", carId=" + carId
				+ ", machineName=" + machineName + ", msgType=" + msgType + ", msgTime=" + msgTime + ", title=" + title
				+ ", content=" + content + ", extData=" + extData + ", remark=" + remark + ", isRead=" + isRead
				+ ", pushMsgType=" + pushMsgType + ", state=" + state + "]";
	}

}
