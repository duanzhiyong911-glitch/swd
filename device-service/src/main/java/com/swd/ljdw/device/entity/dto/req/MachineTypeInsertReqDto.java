package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.base.core.annotation.validate.NotNull;
import com.swd.ljdw.base.core.annotation.validate.Size;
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
@ApiModel("设备类型插入请求实体")
public class MachineTypeInsertReqDto {
	@ApiModelProperty(value = "设备类型名称", required = true)
	@NotBlank(message = "machineTypeName must not be blank")
	@Size(max = 50, message = "machineTypeName size must be between {min} and {max}", transCode = "397")
	private String machineTypeName;

	@ApiModelProperty(value = "是否是无线设备", required = true)
	@NotNull(message = "wireless must not be null")
	private Boolean wireless;

	@ApiModelProperty(value = "敏感关键字 以符号 | 作为分割")
	private String sensitive;

	@ApiModelProperty(value = "域名", required = true)
	@NotBlank(message = "domainName must not be blank")
	@Size(max = 50, message = "domainName size must be between {min} and {max}", transCode = "397")
	private String domainName;

	@ApiModelProperty(value = "定位端口", required = true)
	@NotBlank(message = "locationPort must not be blank")
	@Size(max = 50, message = "locationPort size must be between {min} and {max}", transCode = "397")
	private String locationPort;

	@ApiModelProperty(value = "设备类型 0:其他，1：视频设备")
	private Integer machineType = 0;

	@ApiModelProperty(value = "新备注字段")
	@Size(max = 500, message = "machineRemark size must be between {min} and {max}", transCode = "394")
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

}
