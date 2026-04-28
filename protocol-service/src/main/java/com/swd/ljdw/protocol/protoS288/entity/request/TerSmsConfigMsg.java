/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity.request;

import com.swd.ljdw.protocol.protoS288.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年4月16日  
 */
public class TerSmsConfigMsg {

	private int mainCmd;
	private String imei;
	private PackageData pkg;
	private int subCmd;
	private int configHigh; 
	private int configLow;
	private int config;
	
	public int getMainCmd() {
		return mainCmd;
	}
	public void setMainCmd(int mainCmd) {
		this.mainCmd = mainCmd;
	}
	public String getImei() {
		return imei;
	}
	public void setImei(String imei) {
		this.imei = imei;
	}
	public PackageData getPkg() {
		return pkg;
	}
	public void setPkg(PackageData pkg) {
		this.pkg = pkg;
	}
	public int getSubCmd() {
		return subCmd;
	}
	public void setSubCmd(int subCmd) {
		this.subCmd = subCmd;
	}
	public int getConfigHigh() {
		return configHigh;
	}
	public void setConfigHigh(int configHigh) {
		this.configHigh = configHigh;
	}
	public int getConfigLow() {
		return configLow;
	}
	public void setConfigLow(int configLow) {
		this.configLow = configLow;
	}
	public int getConfig() {
		return config;
	}
	public void setConfig(int config) {
		this.config = config;
	}
	@Override
	public String toString() {
		return "TerSmsConfigMsg [mainCmd=" + mainCmd + ", imei=" + imei + ", pkg=" + pkg + ", subCmd=" + subCmd
				+ ", configHigh=" + configHigh + ", configLow=" + configLow + ", config=" + config + "]";
	}
	
	
}
