package com.swd.ljdw.device.entity.pojo.statussta;

/**
 * 统计总览数据
 * @author Leon 
 * 2017年10月29日 下午4:28:55
 */
public class AccGroupByCarState {
	/** imei */
	private String imei;
	/** Acc状态 */
	private Integer state;
	/** 状态时间 */
	private Integer countTime;

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public Integer getCountTime() {
		return countTime;
	}

	public void setCountTime(Integer countTime) {
		this.countTime = countTime;
	}

	@Override
	public String toString() {
		return "AccGroupByCarState [imei=" + imei + ", state=" + state + ", countTime=" + countTime + "]";
	}

}
