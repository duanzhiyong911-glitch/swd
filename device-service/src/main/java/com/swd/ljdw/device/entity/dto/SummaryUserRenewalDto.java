package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 用户当月已续费设备总量
 * @author: yanliang
 * @create: 2025-05-23 11:25
 **/

@Data
public class SummaryUserRenewalDto {

	@ApiModelProperty ("企业id")
	private Long entId;

	@ApiModelProperty("用户 已续费设备总量")
	private Integer renewalCount;

}
