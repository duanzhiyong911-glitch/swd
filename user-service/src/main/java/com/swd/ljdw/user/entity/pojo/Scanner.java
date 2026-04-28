/**
 * 
 */
package com.swd.ljdw.user.entity.pojo;

/**
 *  @author gsb
 *
 * @date 2020年7月1日  
 */
public class Scanner {
	
	/** imei */
	private String imei;
	/** 定位时间 */
	private String pointDt;
	/** UTC毫秒 */
	private Long longTime;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 是否定位*/
	private Boolean isPointed;
	
	private String barCode;

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getPointDt() {
		return pointDt;
	}

	public void setPointDt(String pointDt) {
		this.pointDt = pointDt;
	}

	public Long getLongTime() {
		return longTime;
	}

	public void setLongTime(Long longTime) {
		this.longTime = longTime;
	}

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

	public Boolean getIsPointed() {
		return isPointed;
	}

	public void setIsPointed(Boolean isPointed) {
		this.isPointed = isPointed;
	}

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String data) {
		this.barCode = data;
	}

	@Override
	public String toString() {
		return "Scanner [imei=" + imei + ", pointDt=" + pointDt + ", longTime=" + longTime + ", lon=" + lon + ", lat="
				+ lat + ", isPointed=" + isPointed + ", barCode=" + barCode + "]";
	}
	
	

}
