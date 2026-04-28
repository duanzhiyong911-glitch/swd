package com.swd.ljdw.device.entity.pojo;

/**
 * 车辆 过期
 * @author saiuna
 * @Date: 2020/11/16  14:36
 */
public class CarExpireBase extends CarBase{

	private String machineName;

	private String imei;

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("CarExpireBase{");
		sb.append("machineName='").append(machineName).append('\'');
		sb.append(", imei='").append(imei).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
