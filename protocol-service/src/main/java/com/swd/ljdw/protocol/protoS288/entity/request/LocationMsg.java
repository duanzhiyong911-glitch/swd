/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity.request;

import com.swd.ljdw.protocol.pojo.Location;
import com.swd.ljdw.protocol.protoS288.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年4月15日  
 */
public class LocationMsg extends Location{
	
	private int gpsStatus;
	
	private int carnullState;
	//里程
	private int mile;
	
	private boolean isPointed; 
	
	private PackageData pkgData;
	
	public int getGpsStatus() {
		return gpsStatus;
	}

	public void setGpsStatus(int gpsStatus) {
		this.gpsStatus = gpsStatus;
	}

	public int getCarnullState() {
		return carnullState;
	}

	public void setCarnullState(int carnullState) {
		this.carnullState = carnullState;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public int getMile() {
		return mile;
	}

	public void setMile(int mile) {
		this.mile = mile;
	}

	public boolean isPointed() {
		return isPointed;
	}

	public void setPointed(boolean isPointed) {
		this.isPointed = isPointed;
	}

	@Override
	public String toString() {
		return "LocationMsg [gpsStatus=" + gpsStatus + ", carnullState=" + carnullState + ", mile=" + mile
				+ ", isPointed=" + isPointed + ", pkgData=" + pkgData + "]";
	}

	
	

}
