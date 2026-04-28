package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 客户直属设备数
 * @author: yanliang
 * @create: 2025-08-25 11:31
 **/
@Data
@Accessors(chain = true)
public class SummaryDeviceCountDto {

	@ApiModelProperty ("企业id")
	private Long entId;

	@ApiModelProperty ("客户设备数")
	private Integer deviceCount;
}
