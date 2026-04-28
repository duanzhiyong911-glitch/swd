/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.entity.request;

import com.swd.ljdw.protocol.protoKKS.entity.PackageData;

/**登录信息
 *  @author gsb
 *
 * @date 2020年4月2日  
 */
public class LoginMsg {
	
	/**终端ID*/
	private String imei;
	/**数据包*/
	private PackageData packageData;
	/**时区语言*/
	private Integer timeZone;
	
	public String getImei() {
		return imei;
	}
	public void setImei(String imei) {
		this.imei = imei;
	}
	public PackageData getPackageData() {
		return packageData;
	}
	public void setPackageData(PackageData packageData) {
		this.packageData = packageData;
	}
	public Integer getTimeZone() {
		return timeZone;
	}
	public void setTimeZone(Integer timeZone) {
		this.timeZone = timeZone;
	}
	@Override
	public String toString() {
		return "LoginMsg [imei=" + imei + ", packageData=" + packageData + ", timeZone=" + timeZone + "]";
	}

}
