package com.swd.ljdw.protocol.protoBSJS15.entity.request;

import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;

public class LoginMsg {
	
	private String imei;
	
	private PackageData pkgData;

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	@Override
	public String toString() {
		return "LoginMsg [imei=" + imei + ", pkgData=" + pkgData + "]";
	}
	
}
