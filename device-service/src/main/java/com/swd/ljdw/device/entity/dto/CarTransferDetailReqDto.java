package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 车辆转移批次详情
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("转移记录详情请求实体")
public class CarTransferDetailReqDto extends PageDto {

	@ApiModelProperty(value = "批次号", required = true)
	private Long transferId;

	@ApiModelProperty(value = "IMEI")
	private String imei;

	@ApiModelProperty(value = "设备类型编号")
	private Integer machineTypeId;

	@ApiModelProperty(value = "原组织id")
	private Long originEntId;

	@ApiModelProperty("设备名称")
	private String machineName;
}
