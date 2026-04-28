package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 设备导入返回值
 */
@Data
@ApiModel("设备型号响应实体")
public class MachineTypeImportRes {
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

	@ApiModelProperty(value = "型号类型，1：其他型号，2热门型号")
	private Integer machineModel;

	@ApiModelProperty(value = "基础型号")
	private Boolean baseType;

	@ApiModelProperty(value = "我司型号")
	private Boolean myCompanyType;

	@ApiModelProperty(value = "设备类型图片URL")
	private String imageUrl;

	@ApiModelProperty(value = "协议")
	private String protocol;
}
