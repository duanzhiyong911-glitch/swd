/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity.request;

import com.swd.ljdw.protocol.protoS100.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年5月9日  
 */
public class LoginMsg {
	

	/**终端ID*/
	private String imei;
	//SIM卡号
	private String simNO;
	/**数据包*/
	private PackageData packageData;
	
	public String getImei() {
		return imei;
	}
	public void setImei(String imei) {
		this.imei = imei;
	}
	
	public String getSimNO() {
		return simNO;
	}
	public void setSimNO(String simNO) {
		this.simNO = simNO;
	}
	public PackageData getPackageData() {
		return packageData;
	}
	public void setPackageData(PackageData packageData) {
		this.packageData = packageData;
	}
	@Override
	public String toString() {
		return "LoginMsg [imei=" + imei + ", simNO=" + simNO + ", packageData=" + packageData + "]";
	}

	

}
