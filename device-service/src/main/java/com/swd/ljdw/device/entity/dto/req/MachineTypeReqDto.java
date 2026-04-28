package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 设备类型
 * @author Leon 
 * 2017年8月21日 下午4:29:59
 */
@Data
@ApiModel("设备类型请求实体")
public class MachineTypeReqDto {

	@ApiModelProperty(value = "设备类型id")
	private Integer machineTypeId;

	@ApiModelProperty(value = "设备类型名称")
	private String machineTypeName;

	@ApiModelProperty(value = "是否是无线设备")
	private Boolean wireless;

	@ApiModelProperty(value = "敏感关键字 以符号 | 作为分割")
	private String sensitive;

	@ApiModelProperty(value = "域名")
	private String domainName;

	@ApiModelProperty(value = "定位端口")
	private String locationPort;

	@ApiModelProperty(value = "设备类型 0:其他，1：视频设备")
	private Integer machineType = 0;

	@ApiModelProperty(value = "新备注字段")
	private String machineRemark;

	@ApiModelProperty(value = "基础型号")
	private Boolean baseType = Boolean.FALSE;

	@ApiModelProperty(value = "我司型号")
	private Boolean myCompanyType = Boolean.FALSE;

	@ApiModelProperty(value = "设备类型图片URL")
	private String imageUrl;

	@ApiModelProperty(value = "协议")
	private String protocol;

	@ApiModelProperty(value = "排序字段")
	private Integer sort;

	@ApiModelProperty(value = "是否展示：0-不展示，1-展示")
	private Integer isDisplay;

	@ApiModelProperty(value = "功能id列表")
	private List<Long> functionIdList;

	@ApiModelProperty(value = "更新时间")
	private String updateTime;

	@ApiModelProperty(value = "功能清单是否更新")
	private Boolean changeFunction;

	@ApiModelProperty(value = "插入类型，0原本接口插入，1型号配置插入")
	private Boolean insertType;

}
