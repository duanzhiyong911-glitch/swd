package com.swd.ljdw.alarm.entity.dto.cache;

/**
 * Acc历史
 * @author Leon 
 * 2018年7月30日 下午8:36:22
 */
public class AccHistory {
	/** imei */
	private String imei;
	/** 定位时间 */
	private String pointDt;
	/** ACC状态 */
	private Integer state;
	/** 停留时间 */
	private Integer time;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/** 备注 */
	private String remark;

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

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public Integer getTime() {
		return time;
	}

	public void setTime(Integer time) {
		this.time = time;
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

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	@Override
	public String toString() {
		return "AccHistory [imei=" + imei + ", pointDt=" + pointDt + ", state=" + state + ", time=" + time + ", lon=" + lon + ", lat=" + lat + ", remark=" + remark + "]";
	}

}
