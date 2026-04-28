/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity.request;

import com.swd.ljdw.protocol.protoS100.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年5月15日  
 */
public class AgpsMsg {
	
	private Double lon;
	
	private Double lat;
	
	private int packageSize;
	
	private int packageIndex;
	
	private PackageData pkg;

	public Double getLon() {
		return lon;
	}

	public void setLon(Double lon) {
		this.lon = lon;
	}

	public Double getLat() {
		return lat;
	}

	public void setLat(Double lat) {
		this.lat = lat;
	}

	public int getPackageSize() {
		return packageSize;
	}

	public void setPackageSize(int packageSize) {
		this.packageSize = packageSize;
	}

	public int getPackageIndex() {
		return packageIndex;
	}

	public void setPackageIndex(int packageIndex) {
		this.packageIndex = packageIndex;
	}

	public PackageData getPkg() {
		return pkg;
	}

	public void setPkg(PackageData pkg) {
		this.pkg = pkg;
	}

	@Override
	public String toString() {
		return "AgpsMsg [lon=" + lon + ", lat=" + lat + ", packageSize=" + packageSize + ", packageIndex="
				+ packageIndex + ", pkg=" + pkg + "]";
	}

	
	

}
