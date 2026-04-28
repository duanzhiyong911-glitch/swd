package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 统计客户设备流失量
 * @author: yanliang
 * @create: 2025-05-23 10:32
 **/

@Data
public class SummaryUserLossCountDto {

	@ApiModelProperty ("企业id")
	private Long entId;

	@ApiModelProperty ("当月设备流失量")
	private Integer lossDeviceCount;
}
