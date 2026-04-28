package com.swd.ljdw.general.entity.pojo;

/**
 *  @author gsb
 *
 * @date 2020年1月2日  
 */
public class BarCode {
	
	 //用户ID
	private Long userId;
	//车辆名称
	private String carNO;
    //imei
	private String imei;
	//用户名称
	private String userName;
	//时间
	private String joinTime;
	//位置
	private String position;
	//条码
	private String barCode;
	//状态
	private Integer state;
	//经度
	private Double lat;
	//纬度
	private Double lon;
	//经度
	private Double latc;
	//纬度
	private Double lonc;
	//barCodeId
	private Integer barCodeId;
	
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public String getImei() {
		return imei;
	}
	public void setImei(String imei) {
		this.imei = imei;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
     
	public String getJoinTime() {
		return joinTime;
	}
	public void setJoinTime(String joinTime) {
		this.joinTime = joinTime;
	}
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public String getBarCode() {
		return barCode;
	}
	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}
	
	public String getCarNO() {
		return carNO;
	}
	public void setCarNO(String carNO) {
		this.carNO = carNO;
	}
	public Integer getState() {
		return state;
	}
	public void setState(Integer state) {
		this.state = state;
	}

	public Double getLat() {
		return lat;
	}
	public void setLat(Double lat) {
		this.lat = lat;
	}
	public Double getLon() {
		return lon;
	}
	public void setLon(Double lon) {
		this.lon = lon;
	}
	
	public Integer getBarCodeId() {
		return barCodeId;
	}
	public void setBarCodeId(Integer barCodeId) {
		this.barCodeId = barCodeId;
	}
	
	public Double getLatc() {
		return latc;
	}
	public void setLatc(Double latc) {
		this.latc = latc;
	}
	public Double getLonc() {
		return lonc;
	}
	public void setLonc(Double lonc) {
		this.lonc = lonc;
	}
	
	@Override
	public String toString() {
		return "BarCode [userId=" + userId + ", carNO=" + carNO + ", imei=" + imei + ", userName=" + userName
				+ ", joinTime=" + joinTime + ", position=" + position + ", barCode=" + barCode + ", state=" + state
				+ ", lat=" + lat + ", lon=" + lon + ", latc=" + latc + ", lonc=" + lonc + ", barCodeId=" + barCodeId
				+ "]";
	}
	
	
}
