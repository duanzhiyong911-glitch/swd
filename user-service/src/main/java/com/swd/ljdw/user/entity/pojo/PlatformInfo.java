package com.swd.ljdw.user.entity.pojo;

/**
 * 网页平台信息
 * @author Leon 
 * 2017年10月14日 下午4:10:11
 */
public class PlatformInfo {
	/** 我的信息 */
	private User user;
	/** 父代理商信息 */
	private User parentUser;
	/** 设备总数 */
	private Integer allCount;
	/** 库存数量 */
	private Integer underCount;
	/** 到期数量 */
	private Integer expireCount;
	/** 在线数量 */
	private Integer onlineCount;
	/** 普通导入点 */
	private Integer commonImportCount;
	/** 终身导入点 */
	private Integer lifeImportCount;
	/** 年卡数量 */
	private Integer yearCardCount;
	/** 终身卡数量 */
	private Integer lifeCardCount;
	/** 子用户总数 */
	private Integer allSubuser;

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public User getParentUser() {
		return parentUser;
	}

	public void setParentUser(User parentUser) {
		this.parentUser = parentUser;
	}

	public Integer getAllCount() {
		return allCount;
	}

	public void setAllCount(Integer allCount) {
		this.allCount = allCount;
	}

	public Integer getUnderCount() {
		return underCount;
	}

	public void setUnderCount(Integer underCount) {
		this.underCount = underCount;
	}

	public Integer getExpireCount() {
		return expireCount;
	}

	public void setExpireCount(Integer expireCount) {
		this.expireCount = expireCount;
	}

	public Integer getOnlineCount() {
		return onlineCount;
	}

	public void setOnlineCount(Integer onlineCount) {
		this.onlineCount = onlineCount;
	}

	public Integer getCommonImportCount() {
		return commonImportCount;
	}

	public void setCommonImportCount(Integer commonImportCount) {
		this.commonImportCount = commonImportCount;
	}

	public Integer getLifeImportCount() {
		return lifeImportCount;
	}

	public void setLifeImportCount(Integer lifeImportCount) {
		this.lifeImportCount = lifeImportCount;
	}

	public Integer getYearCardCount() {
		return yearCardCount;
	}

	public void setYearCardCount(Integer yearCardCount) {
		this.yearCardCount = yearCardCount;
	}

	public Integer getLifeCardCount() {
		return lifeCardCount;
	}

	public void setLifeCardCount(Integer lifeCardCount) {
		this.lifeCardCount = lifeCardCount;
	}

	public Integer getAllSubuser() {
		return allSubuser;
	}

	public void setAllSubuser(Integer allSubuser) {
		this.allSubuser = allSubuser;
	}

	@Override
	public String toString() {
		return "PlatformInfo [user=" + user + ", parentUser=" + parentUser + ", allCount=" + allCount + ", underCount="
				+ underCount + ", expireCount=" + expireCount + ", onlineCount=" + onlineCount + ", commonImportCount="
				+ commonImportCount + ", lifeImportCount=" + lifeImportCount + ", yearCardCount=" + yearCardCount
				+ ", lifeCardCount=" + lifeCardCount + ", allSubuser=" + allSubuser + "]";
	}

}
