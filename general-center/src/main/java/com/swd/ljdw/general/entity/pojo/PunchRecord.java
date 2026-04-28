package com.swd.ljdw.general.entity.pojo;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 打卡记录
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public class PunchRecord implements Serializable {


	private static final long serialVersionUID = -1469324135058136610L;
	@ApiModelProperty(value = "自增pk")
	private Long recordId;

	@ApiModelProperty(value = "imei")
	private String imei;

	@ApiModelProperty(value = "打卡类型, 1: 上班; 2: 下班")
	private Integer type;

	@ApiModelProperty(value = "经度")
	private Double lon;

	@ApiModelProperty(value = "纬度")
	private Double lat;

	@ApiModelProperty(value = "校准经度")
	private Double lonc;

	@ApiModelProperty(value = "校准纬度")
	private Double latc;

	@ApiModelProperty(value = "设备名称-业务")
	private String machineName;

	@ApiModelProperty(value = "状态, 0: 正常; 1: 早退; 2: 迟到; 默认 0")
	private Integer state;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "创建时间")
	private String createTime;

	@ApiModelProperty(value = "更新时间")
	private String updateTime;

	@ApiModelProperty(value = "打卡时间")
	private String punchTime;

	@ApiModelProperty(value = "业务-地址")
	private String address;

	@ApiModelProperty(value = "业务-所属用户")
	private String name;


	public PunchRecord() {
	}

	public PunchRecord(String machineName, Integer state, String address, String name, String punchTime, Integer type) {
		this.machineName = machineName;
		this.state = state;
		this.address = address;
		this.name = name;
		this.punchTime = punchTime;
		this.type = type;
	}

	public PunchRecord(String punchTime) {
		this.punchTime = punchTime;
	}

	public Long getRecordId() {
		return recordId;
	}

	public void setRecordId(Long recordId) {
		this.recordId = recordId;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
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

	public Double getLonc() {
		return lonc;
	}

	public void setLonc(Double lonc) {
		this.lonc = lonc;
	}

	public Double getLatc() {
		return latc;
	}

	public void setLatc(Double latc) {
		this.latc = latc;
	}

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public String getPunchTime() {
		return punchTime;
	}

	public void setPunchTime(String punchTime) {
		this.punchTime = punchTime;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("PunchRecord{");
		sb.append("recordId=").append(recordId);
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", type=").append(type);
		sb.append(", lon=").append(lon);
		sb.append(", lat=").append(lat);
		sb.append(", lonc=").append(lonc);
		sb.append(", latc=").append(latc);
		sb.append(", machineName='").append(machineName).append('\'');
		sb.append(", state=").append(state);
		sb.append(", remark='").append(remark).append('\'');
		sb.append(", createTime='").append(createTime).append('\'');
		sb.append(", updateTime='").append(updateTime).append('\'');
		sb.append(", punchTime='").append(punchTime).append('\'');
		sb.append(", address='").append(address).append('\'');
		sb.append(", name='").append(name).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
