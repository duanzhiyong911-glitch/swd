package com.swd.ljdw.protocol.protoGM03.entity.request;

import com.swd.ljdw.protocol.protoGM03.entity.PackageData;

public class LoginMsg {
	
	private String imei;
	
	private int lang;
	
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

	public int getLang() {
		return lang;
	}

	public void setLang(int lang) {
		this.lang = lang;
	}

	@Override
	public String toString() {
		return "LoginMsg [imei=" + imei + ", pkgData=" + pkgData + ", lang=" + lang + "]";
	}
	
}
