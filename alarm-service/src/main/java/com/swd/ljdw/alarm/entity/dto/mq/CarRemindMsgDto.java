package com.swd.ljdw.alarm.entity.dto.mq;

public class CarRemindMsgDto {
	private String remindMsgId;
	private String itemName;
	private String remindTime;
	private String remindTimeLocal;
	private String remark;
	private Long carId;
	private String machineName;
	private Long userId;
	private Integer userType;
	private String createTime;
	private Boolean readFlag;

	public String getRemindMsgId() {
		return remindMsgId;
	}

	public void setRemindMsgId(String remindMsgId) {
		this.remindMsgId = remindMsgId;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getRemindTime() {
		return remindTime;
	}

	public void setRemindTime(String remindTime) {
		this.remindTime = remindTime;
	}

	public String getRemindTimeLocal() {
		return remindTimeLocal;
	}

	public void setRemindTimeLocal(String remindTimeLocal) {
		this.remindTimeLocal = remindTimeLocal;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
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

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public Boolean getReadFlag() {
		return readFlag;
	}

	public void setReadFlag(Boolean readFlag) {
		this.readFlag = readFlag;
	}

	@Override
	public String toString() {
		return "CarRemindMsg [remindMsgId=" + remindMsgId + ", itemName=" + itemName + ", remindTime=" + remindTime
				+ ", remindTimeLocal=" + remindTimeLocal + ", remark=" + remark + ", carId=" + carId + ", machineName="
				+ machineName + ", userId=" + userId + ", userType=" + userType + ", createTime=" + createTime
				+ ", readFlag=" + readFlag + "]";
	}

}
