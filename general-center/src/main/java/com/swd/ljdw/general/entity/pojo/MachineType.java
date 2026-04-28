package com.swd.ljdw.general.entity.pojo;

import io.swagger.annotations.ApiModelProperty;

/**
 * 设备类型
 * @author Leon 
 * 2017年8月21日 下午4:29:59
 */
public class MachineType {
	@ApiModelProperty(value = "设备类型id")
	private Integer machineTypeId;
	@ApiModelProperty(value = "设备类型名称")
	private String machineTypeName;
	@ApiModelProperty(value = "是否是无线设备")
	private Boolean wireless;
	@ApiModelProperty(value = "备注")
	private String remark;
	@ApiModelProperty(value = "敏感关键字 以符号 | 作为分割")
	private String sensitive;
	@ApiModelProperty(value = "定位域名")
	private String domainName;
	@ApiModelProperty(value = "定位端口")
	private String locationPort;
	@ApiModelProperty(value = "设备类型 0:其他，1：视频设备")
	private Integer machineType;


	public MachineType() {
	}

	public MachineType(Integer machineTypeId, String machineTypeName) {
		this.machineTypeId = machineTypeId;
		this.machineTypeName = machineTypeName;
	}

	public Integer getMachineTypeId() {
		return machineTypeId;
	}

	public void setMachineTypeId(Integer machineTypeId) {
		this.machineTypeId = machineTypeId;
	}

	public String getMachineTypeName() {
		return machineTypeName;
	}

	public void setMachineTypeName(String machineTypeName) {
		this.machineTypeName = machineTypeName;
	}

	public Boolean getWireless() {
		return wireless;
	}

	public void setWireless(Boolean wireless) {
		this.wireless = wireless;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getSensitive() {
		return sensitive;
	}

	public void setSensitive(String sensitive) {
		this.sensitive = sensitive;
	}

	public String getDomainName() {
		return domainName;
	}

	public void setDomainName(String domainName) {
		this.domainName = domainName;
	}

	public String getLocationPort() {
		return locationPort;
	}

	public void setLocationPort(String locationPort) {
		this.locationPort = locationPort;
	}

	public Integer getMachineType() {
		return machineType;
	}

	public void setMachineType(Integer machineType) {
		this.machineType = machineType;
	}

	@Override
	public String toString() {
		return "MachineType{" +
				"machineTypeId=" + machineTypeId +
				", machineTypeName='" + machineTypeName + '\'' +
				", wireless=" + wireless +
				", remark='" + remark + '\'' +
				", sensitive='" + sensitive + '\'' +
				", domainName='" + domainName + '\'' +
				", locationPort='" + locationPort + '\'' +
				", machineType=" + machineType +
				'}';
	}
}
