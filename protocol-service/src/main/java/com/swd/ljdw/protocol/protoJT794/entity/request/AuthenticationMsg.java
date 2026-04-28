package com.swd.ljdw.protocol.protoJT794.entity.request;

import com.swd.ljdw.protocol.protoJT794.entity.PackageData;

public class AuthenticationMsg {
	private String authCode;

	private PackageData pkgData;
	
	public AuthenticationMsg() {
	}

	public void setAuthCode(String authCode) {
		this.authCode = authCode;
	}

	public String getAuthCode() {
		return authCode;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	@Override
	public String toString() {
		return "TerminalAuthenticationMsg [authCode=" + authCode + ", pkgData=" + pkgData + "]";
	}

}
