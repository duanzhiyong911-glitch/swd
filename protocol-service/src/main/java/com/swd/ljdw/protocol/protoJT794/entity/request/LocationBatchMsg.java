package com.swd.ljdw.protocol.protoJT794.entity.request;

import java.util.List;

import com.swd.ljdw.protocol.protoJT794.entity.PackageData;

/**
 * 位置信息汇报消息
 *
 */
public class LocationBatchMsg {
	
	private List<LocationMsg> locationInfoMsg;
	
	private int posType;
	
	private PackageData pkgData;
	
	public LocationBatchMsg() {
	}

	public List<LocationMsg> getLocationInfoMsg() {
		return locationInfoMsg;
	}

	public void setLocationInfoMsg(List<LocationMsg> locationInfoMsg) {
		this.locationInfoMsg = locationInfoMsg;
	}

	public int getPosType() {
		return posType;
	}

	public void setPosType(int posType) {
		this.posType = posType;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	@Override
	public String toString() {
		return "LocationInfoBatchMsg [locationInfoMsg=" + locationInfoMsg + ", posType=" + posType + ", pkgData="
				+ pkgData + "]";
	}

}
