package com.swd.ljdw.device.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 设备类型
 * @author Leon 
 * 2017年8月21日 下午4:29:59
 */
@Data
public class MachineType{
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
	@ApiModelProperty("业务类型，1：toB 2：toC")
	private Integer buzType;
	@ApiModelProperty(value = "新备注字段")
	private String machineRemark;
	@ApiModelProperty(value = "基础型号")
	private Boolean baseType;
	@ApiModelProperty(value = "我司型号")
	private Boolean myCompanyType;
	@ApiModelProperty(value = "设备类型图片URL")
	private String imageUrl;
	@ApiModelProperty(value = "协议")
	private String protocol;
	@ApiModelProperty(value = "排序字段")
	private Integer sort;
	@ApiModelProperty(value = "是否展示：0-不展示，1-展示")
	private Integer isDisplay;

	public MachineType() {
	}

	public MachineType(Integer machineTypeId, String machineTypeName) {
		this.machineTypeId = machineTypeId;
		this.machineTypeName = machineTypeName;
	}
}
