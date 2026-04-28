package com.swd.ljdw.device.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description: 销售设备详情请求参数
 * @author: yanliang
 * @create: 2025-09-17 10:56
 **/
@Data
@ApiModel (value = "销售设备详情请求参数")
public class SalePreCheckReq {

	@ApiModelProperty(value = "目标用户id对应entId")
	private Long targetUserId;

	@ApiModelProperty("用户到期时间")
	private String customExpireTime;

	@ApiModelProperty (value = "imei数组")
	private List<String> imei;
}
