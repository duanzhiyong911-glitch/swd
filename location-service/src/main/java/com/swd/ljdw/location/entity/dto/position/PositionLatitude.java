package com.swd.ljdw.location.entity.dto.position;

import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;

import java.util.ArrayList;
import java.util.List;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/  
public class PositionLatitude {
	/** imei */
	private String imei;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;

	private Long longTime;



	/**
	 * LBS信息
	 */
	private LbsInfo lbsInfo;

	/**
	 * WIFI信息
	 */
	private List<WifiInfo> wifiInfoList = new ArrayList<>();

	private Integer calculateType;

	public Integer getCalculateType() {
		return calculateType;
	}

	public void setCalculateType(Integer calculateType) {
		this.calculateType = calculateType;
	}


	public List<WifiInfo> getWifiInfoList() {
		return wifiInfoList;
	}

	public void setWifiInfoList(List<WifiInfo> wifiInfoList) {
		this.wifiInfoList = wifiInfoList;
	}



	public LbsInfo getLbsInfo() {
		return lbsInfo;
	}

	public void setLbsInfo(LbsInfo lbsInfo) {
		this.lbsInfo = lbsInfo;
	}

	public Long getLongTime() {
		return longTime;
	}

	public void setLongTime(Long longTime) {
		this.longTime = longTime;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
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

	@Override
	public String toString() {
		return "PositionLatitude{" +
				"imei='" + imei + '\'' +
				", lon=" + lon +
				", lat=" + lat +
				", longTime=" + longTime +
				'}';
	}
}
