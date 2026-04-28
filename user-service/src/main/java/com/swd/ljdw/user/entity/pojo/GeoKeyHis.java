package com.swd.ljdw.user.entity.pojo;

/**
 * GEO key配置
 * @author Leon 
 * 2018年12月3日 下午4:47:19
 */
public class GeoKeyHis {
	/** geoKeyId */
	private Integer geoKeyId;
	/**名称*/
	private String name;
	/** key */
	private String geoKey;
	/**客户端类型*/
	private Integer clientType;
	/**平台代码*/
	private Integer platformCode;
	/** 添加时间 */
	private String addTime;
	/** 是否停用 */
	private Boolean stop;
	/** 备注 */
	private String remark;
	/** 库存量 */
	private Integer amount;
	/** 周期类型：1按天，2按月  */
	private Integer periodType;
	/** 地址解析平台：1、腾讯；2、谷歌；3、百度；4、其它平台  */
	private Integer addressParsePlatform;
	/** 是否定制Key */
	private Boolean custom;
	/** 数据导入时间 */
	private String createTime;
	
	public Integer getGeoKeyId() {
		return geoKeyId;
	}

	public void setGeoKeyId(Integer geoKeyId) {
		this.geoKeyId = geoKeyId;
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getGeoKey() {
		return geoKey;
	}

	public void setGeoKey(String geoKey) {
		this.geoKey = geoKey;
	}
	
	public Integer getClientType() {
		return clientType;
	}

	public void setClientType(Integer clientType) {
		this.clientType = clientType;
	}

	public Integer getPlatformCode() {
		return platformCode;
	}

	public void setPlatformCode(Integer platformCode) {
		this.platformCode = platformCode;
	}

	public String getAddTime() {
		return addTime;
	}

	public void setAddTime(String addTime) {
		this.addTime = addTime;
	}

	public Boolean getStop() {
		return stop;
	}

	public void setStop(Boolean stop) {
		this.stop = stop;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	public Integer getAmount() {
		return amount;
	}

	public void setAmount(Integer amount) {
		this.amount = amount;
	}

	public Integer getPeriodType() {
		return periodType;
	}

	public void setPeriodType(Integer periodType) {
		this.periodType = periodType;
	}

	public Integer getAddressParsePlatform() {
		return addressParsePlatform;
	}

	public void setAddressParsePlatform(Integer addressParsePlatform) {
		this.addressParsePlatform = addressParsePlatform;
	}
	
	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public Boolean getCustom() {
		return custom;
	}

	public void setCustom(Boolean custom) {
		this.custom = custom;
	}

	@Override
	public String toString() {
		return "GeoKeyHis [geoKeyId=" + geoKeyId + ", name=" + name + ", geoKey=" + geoKey + ", clientType="
				+ clientType + ", platformCode=" + platformCode + ", addTime=" + addTime + ", stop=" + stop
				+ ", remark=" + remark + ", amount=" + amount + ", periodType=" + periodType + ", addressParsePlatform="
				+ addressParsePlatform + ", custom=" + custom + ", createTime=" + createTime + "]";
	}

}
