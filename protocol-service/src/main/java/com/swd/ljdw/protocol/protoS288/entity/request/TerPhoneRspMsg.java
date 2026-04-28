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
public class TerPhoneRspMsg {
	
	private int mainCmd;
	private int subCmd ;
	private String message;
	private String imei;
	private PackageData pkg;
	public int getSubCmd() {
		return subCmd;
	}
	public void setSubCmd(int subCmd) {
		this.subCmd = subCmd;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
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
	
	public int getMainCmd() {
		return mainCmd;
	}
	public void setMainCmd(int mainCmd) {
		this.mainCmd = mainCmd;
	}
	@Override
	public String toString() {
		return "TerPhoneRspMsg [mainCmd=" + mainCmd + ", subCmd=" + subCmd + ", message=" + message + ", imei=" + imei
				+ ", pkg=" + pkg + "]";
	}
	
	

}
