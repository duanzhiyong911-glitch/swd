/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.entity.request;

import com.swd.ljdw.protocol.protoKKS.entity.PackageData;

/**终端应答
 *  @author gsb
 *
 * @date 2020年4月2日  
 */
public class TerminalReplyMsg {
	
	private String imei;
	//对应平台的消息流水号
	private int downFolwId;
	private int enCode;
	private String result;
	
	private PackageData packageData;

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public int getDownFolwId() {
		return downFolwId;
	}

	public void setDownFolwId(int downFolwId) {
		this.downFolwId = downFolwId;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public PackageData getPackageData() {
		return packageData;
	}

	public void setPackageData(PackageData packageData) {
		this.packageData = packageData;
	}

	public int getEnCode() {
		return enCode;
	}

	public void setEnCode(int enCode) {
		this.enCode = enCode;
	}
	@Override
	public String toString() {
		return "TerminalReplyMsg [imei=" + imei + ", downFolwId=" + downFolwId + ", enCode=" + enCode + ", result="
				+ result + ", packageData=" + packageData + "]";
	}

}
