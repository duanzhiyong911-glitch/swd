package com.swd.ljdw.device.entity.pojo;

/**
 * 车辆分组统计
 * @author Leon 
 * 2018年12月25日 上午9:50:36
 */
public class CarGroupStat {
	/** 车辆分组id */
	private Integer carGroupId;
	/** 总数 */
	private Integer allCount=0;
	/** 在线数量 */
	private Integer onlineCount=0;
	/** 离线数量 */
	private Integer offlineCount=0;
	/** 未用数量 */
	private Integer notActiveCount=0;

	public Integer getCarGroupId() {
		return carGroupId;
	}

	public void setCarGroupId(Integer carGroupId) {
		this.carGroupId = carGroupId;
	}

	public Integer getAllCount() {
		return allCount;
	}

	public void setAllCount(Integer allCount) {
		this.allCount = allCount;
	}

	public Integer getOnlineCount() {
		return onlineCount;
	}

	public void setOnlineCount(Integer onlineCount) {
		this.onlineCount = onlineCount;
	}

	public Integer getOfflineCount() {
		return offlineCount;
	}

	public void setOfflineCount(Integer offlineCount) {
		this.offlineCount = offlineCount;
	}

	public Integer getNotActiveCount() {
		return notActiveCount;
	}

	public void setNotActiveCount(Integer notActiveCount) {
		this.notActiveCount = notActiveCount;
	}

	@Override
	public String toString() {
		return "CarGroupStat [carGroupId=" + carGroupId + ", allCount=" + allCount + ", onlineCount=" + onlineCount + ", offlineCount=" + offlineCount + ", notActiveCount=" + notActiveCount + "]";
	}

}
