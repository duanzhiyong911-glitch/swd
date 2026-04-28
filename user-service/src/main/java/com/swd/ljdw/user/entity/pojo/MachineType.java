package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 设备类型
 * @author Leon 
 * 2017年8月21日 下午4:29:59
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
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

}
