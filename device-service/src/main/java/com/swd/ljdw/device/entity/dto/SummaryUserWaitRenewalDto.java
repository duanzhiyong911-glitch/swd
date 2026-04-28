package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 统计用户待续费设备信息
 * @author: yanliang
 * @create: 2025-05-22 15:00
 **/

@Data
@Accessors(chain = true)
public class SummaryUserWaitRenewalDto {

	@ApiModelProperty("企业id")
	private Long entId;

	@ApiModelProperty("设备id")
	private Long carId;

	private String imei;

	@ApiModelProperty("用户 待续费设备总量")
	private Integer waitRenewalCount;
}
