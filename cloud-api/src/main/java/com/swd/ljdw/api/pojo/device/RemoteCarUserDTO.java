package com.swd.ljdw.api.pojo.device;

import lombok.Data;

import java.io.Serializable;

/**
 * @description: 用户车辆
 * @author: yanliang
 * @create: 2025-05-06 10:26
 **/

@Data
public class RemoteCarUserDTO implements Serializable {

	/** 车辆id */
	private Long carId;

	private String imei;

	/**  客户id */
	private Long entId;

	/** 用户名称 */
	private String userName;

	private String machineName;

}
