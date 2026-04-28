package com.swd.ljdw.location.entity.dto.comsumer;

public class Terminal {
	
	private Integer machineTypeId;
	
	private Boolean wireless;
	
	private String imei;
	
	private String activeTime;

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

	@Override
	public String toString() {
		return "Terminal [machineTypeId=" + machineTypeId + ", wireless=" + wireless + ", imei=" + imei
				+ ", activeTime=" + activeTime + "]";
	}
	
}
