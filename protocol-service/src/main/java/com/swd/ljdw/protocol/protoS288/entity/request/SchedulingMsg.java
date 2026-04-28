/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity.request;

import com.swd.ljdw.protocol.protoS288.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年4月15日  
 */
public class SchedulingMsg {
	//调度短信数据
	private String message;
	//设备版本数据
	private String data;
	//mainCmd
	private int mainCmd;
	//subCmd
	private int subCmd;
	//flag
	private int flag;
		
	private String imei;
	
	private PackageData pkg;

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

	public int getSubCmd() {
		return subCmd;
	}

	public void setSubCmd(int subCmd) {
		this.subCmd = subCmd;
	}

	public int getFlag() {
		return flag;
	}

	public void setFlag(int flag) {
		this.flag = flag;
	}
	
	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "SchedulingMsg [message=" + message + ", data=" + data + ", mainCmd=" + mainCmd + ", subCmd=" + subCmd
				+ ", flag=" + flag + ", imei=" + imei + ", pkg=" + pkg + "]";
	}
    
}
