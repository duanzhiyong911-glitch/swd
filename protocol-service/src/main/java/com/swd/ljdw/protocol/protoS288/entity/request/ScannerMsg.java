/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity.request;

import com.swd.ljdw.protocol.protoS288.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年7月1日  
 */
public class ScannerMsg {
	
	private Long longTime;
	
	private Integer pointType;
	
	private Double latitude;
	
	private Double longitude;
	
	private String barcode;
	
	private PackageData pData;
	
	private String imei;
	
	private Integer subSigal;

	public Long getLongTime() {
		return longTime;
	}

	public void setLongTime(Long longTime) {
		this.longTime = longTime;
	}

	public Integer getPointType() {
		return pointType;
	}

	public void setPointType(Integer pointType) {
		this.pointType = pointType;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public PackageData getpData() {
		return pData;
	}

	public void setpData(PackageData pData) {
		this.pData = pData;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getSubSigal() {
		return subSigal;
	}

	public void setSubSigal(Integer subSigal) {
		this.subSigal = subSigal;
	}

	public String getBarcode() {
		return barcode;
	}

	public void setBarcode(String barcode) {
		this.barcode = barcode;
	}

	@Override
	public String toString() {
		return "ScannerMsg [longTime=" + longTime + ", pointType=" + pointType + ", latitude=" + latitude
				+ ", longitude=" + longitude + ", barcode=" + barcode + ", pData=" + pData + ", imei=" + imei
				+ ", subSigal=" + subSigal + "]";
	}

	
}
