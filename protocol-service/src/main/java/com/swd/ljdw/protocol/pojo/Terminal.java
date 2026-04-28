package com.swd.ljdw.protocol.pojo;

import java.io.Serializable;

public class Terminal implements Serializable{
	/**
	 * ehcache本地缓序列化到磁盘使用
	 */
	private static final long serialVersionUID = 1L;

	private Integer machineTypeId;
	
	private Boolean wireless;
	
	private String imei;
	
	private String activeTime;
	
	private String gate;

	public Integer getMachineTypeId() {
		return machineTypeId;
	}

	public void setMachineTypeId(Integer machineTypeId) {
		this.machineTypeId = machineTypeId;
	}

	public Boolean getWireless() {
		return wireless;
	}

	public void setWireless(Boolean wireless) {
		this.wireless = wireless;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getActiveTime() {
		return activeTime;
	}

	public void setActiveTime(String activeTime) {
		this.activeTime = activeTime;
	}

	public String getGate() {
		return gate;
	}

	public void setGate(String gate) {
		this.gate = gate;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	@Override
	public String toString() {
		return "Terminal [machineTypeId=" + machineTypeId + ", wireless=" + wireless + ", imei=" + imei
				+ ", activeTime=" + activeTime + ", gate=" + gate + "]";
	}
	
}
