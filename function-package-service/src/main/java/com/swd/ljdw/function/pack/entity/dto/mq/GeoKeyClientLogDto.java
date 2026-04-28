package com.swd.ljdw.function.pack.entity.dto.mq;

public class GeoKeyClientLogDto {
	private Long geoKeyClientLogId;
	private String clientType;
	private Long device;
	private String deviceName;
	private String clientTime;
	private String location;
	private String router;
	private String createTime;
	private String date;

	public Long getGeoKeyClientLogId() {
		return geoKeyClientLogId;
	}

	public void setGeoKeyClientLogId(Long geoKeyClientLogId) {
		this.geoKeyClientLogId = geoKeyClientLogId;
	}

	public String getClientType() {
		return clientType;
	}

	public void setClientType(String clientType) {
		this.clientType = clientType;
	}

	public Long getDevice() {
		return device;
	}

	public void setDevice(Long device) {
		this.device = device;
	}

	public String getDeviceName() {
		return deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getClientTime() {
		return clientTime;
	}

	public void setClientTime(String clientTime) {
		this.clientTime = clientTime;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getRouter() {
		return router;
	}

	public void setRouter(String router) {
		this.router = router;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	@Override
	public String toString() {
		return "GeoKeyClientLog [geoKeyClientLogId=" + geoKeyClientLogId + ", clientType=" + clientType + ", device="
				+ device + ", deviceName=" + deviceName + ", clientTime=" + clientTime + ", location=" + location
				+ ", router=" + router + ", createTime=" + createTime + ", date=" + date + "]";
	}

}
