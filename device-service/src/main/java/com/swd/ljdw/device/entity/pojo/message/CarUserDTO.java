package com.swd.ljdw.device.entity.pojo.message;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户车辆
 * @author: saiuna
 * @Date: 2020/10/10  9:44
 */
@Data
public class CarUserDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 车辆id */
	private Long carId;

	private String imei;

	/** 用户id */
	private Long userId;

	/** 用户名称 */
	private String userName;

	private String machineName;
}
