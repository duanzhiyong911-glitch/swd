package com.swd.ljdw.alarm.entity.dto.mq;

import java.io.Serializable;

/**
 * 里程保养消息
 *
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
public class CarMaintenanceMsgDto implements Serializable {


	private static final long serialVersionUID = 8861415311698793140L;
	/**
	 * pk
	 */
	private String maintainMsgId;
	/**
	 * 车辆编号
	 */
	private Long carId;
	/**
	 * 设备名称
	 */
	private String machineName;
	/**
	 * 用户编号
	 */
	private Long userId;
	/**
	 * 用户类型
	 */
	private Integer userType;
	/**
	 * $column.comments
	 */
	private String createTime;
	/**
	 * 0 已读
	 */
	private Boolean readFlag;
	/**
	 * 备注
	 */
	private String remark;
	/**
	 * 提醒状态 1：首次达到100km， 2： 达到指定里程， 3：邮箱设定前3天，4到达邮箱指定日期
	 */
	private Integer state;
	/**当前里程*/
	private Integer mileages;

	/**保养日期*/
	private String nextTime;
	/**保养里程*/
	private Integer nextMileage;

	public CarMaintenanceMsgDto() {
	}

	public CarMaintenanceMsgDto(String maintainMsgId, Long carId, String machineName, Long userId, Integer userType, String createTime, String remark, Integer state, Integer mileages) {
		this.maintainMsgId = maintainMsgId;
		this.carId = carId;
		this.machineName = machineName;
		this.userId = userId;
		this.userType = userType;
		this.createTime = createTime;
		this.readFlag = Boolean.TRUE;
		this.remark = remark;
		this.state = state;
		this.mileages = mileages;
	}

	public String getMaintainMsgId() {
		return maintainMsgId;
	}

	public void setMaintainMsgId(String maintainMsgId) {
		this.maintainMsgId = maintainMsgId;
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

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public Integer getMileages() {
		return mileages;
	}

	public void setMileages(Integer mileages) {
		this.mileages = mileages;
	}

	public String getNextTime() {
		return nextTime;
	}

	public void setNextTime(String nextTime) {
		this.nextTime = nextTime;
	}

	public Integer getNextMileage() {
		return nextMileage;
	}

	public void setNextMileage(Integer nextMileage) {
		this.nextMileage = nextMileage;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("CarMaintenanceMsg{");
		sb.append("maintainMsgId='").append(maintainMsgId).append('\'');
		sb.append(", carId=").append(carId);
		sb.append(", machineName='").append(machineName).append('\'');
		sb.append(", userId=").append(userId);
		sb.append(", userType=").append(userType);
		sb.append(", createTime='").append(createTime).append('\'');
		sb.append(", readFlag=").append(readFlag);
		sb.append(", remark='").append(remark).append('\'');
		sb.append(", state=").append(state);
		sb.append(", mileages=").append(mileages);
		sb.append('}');
		return sb.toString();
	}
}
