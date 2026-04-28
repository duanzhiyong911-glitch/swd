package com.swd.ljdw.api.pojo.function.pack;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @description: 统计订单已续费设备数量
 * @author: yanliang
 * @create: 2025-10-15 18:19
 **/
@Data
@Accessors(chain = true)
public class RemoteSummaryOrderDeviceReqDto {

	@ApiModelProperty("当前月开始时间")
	private String currentMonthBeginTime;

	@ApiModelProperty("当前月结束时间")
	private String currentMonthEndTime;

	@ApiModelProperty("企业ID列表")
	private List<Long> entIds;

	@ApiModelProperty("待续费设备列表")
	private List<String> waitRenewalDeviceImeiList;

	@ApiModelProperty("待续费设备请求列表")
	private List<RemoteWaitRenewalDeviceReqDto> waitRenewalDeviceReqDtoList;
}
