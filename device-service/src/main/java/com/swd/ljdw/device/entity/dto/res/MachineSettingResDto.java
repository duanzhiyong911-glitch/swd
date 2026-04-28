package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 设备类型
 * @author Leon 
 * 2017年8月21日 下午4:29:59
 */
@Data
@ApiModel("型号配置信息响应实体")
public class MachineSettingResDto {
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

	@ApiModelProperty(value = "域名")
	private String domainName;

	@ApiModelProperty(value = "定位端口")
	private String locationPort;

	@ApiModelProperty(value = "设备类型 0:其他，1：视频设备")
	private Integer machineType;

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

	@ApiModelProperty(value = "型号别名")
	private String machineTypeAlias;

	@ApiModelProperty(value = "更新时间")
	private String updateTime;

}
