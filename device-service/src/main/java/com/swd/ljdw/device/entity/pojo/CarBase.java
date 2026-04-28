package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

/**
 * 车辆
 * @author Leon 
 * 2017年8月18日 下午5:48:32
 */
@Data
public class CarBase {
	/** 车辆id */
	private Long carId;
	/** 用户id */
	private Long userId;
	/** 平台到期时间 */
	private String platformTime;
	/** 用户到期时间 */
	private String serviceTime;

	private Integer serviceTimeCount ;
}
