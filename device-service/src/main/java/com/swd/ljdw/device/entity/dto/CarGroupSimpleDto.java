package com.swd.ljdw.device.entity.dto;

import lombok.Data;

/**
 * 车辆分组简单字段
 * @author Leon 
 * 2017年9月8日 下午8:19:27
 */
@Data
public class CarGroupSimpleDto {
	/** 车辆id */
	private Long carId;
	/** imei */
	private String imei;
}
