package com.swd.ljdw.api.pojo.function.pack;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 待续费设备请求
 * @author: yanliang
 * @create: 2025-11-20 11:37
 **/
@Data
@Accessors(chain = true)
public class RemoteWaitRenewalDeviceReqDto {

	private Long entId;

	private String imei;

}
