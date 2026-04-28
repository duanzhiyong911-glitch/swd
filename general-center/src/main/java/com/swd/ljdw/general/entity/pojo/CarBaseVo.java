package com.swd.ljdw.general.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆
 * @author: saiuna
 * @Date: 2020/11/17  14:10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarBaseVo {
	/** 车辆id */
	private Long carId;
	/** 部门id */
	private Long deptId;
	/** 组织id */
	private Long entId;
	/** 平台到期时间 */
	private String platformTime;
	/** 用户到期时间 */
	private String serviceTime;

	/** 设备名称 */
	private String machineName;

	/** imei */
	private String imei;

	private Long expireDay;

	private String name;

//	private String activeTime;
//
//	private Integer machineType;
//
//	private Integer serviceState;
//
//	/**业务字段： 是否绑定围栏*/
//	private Boolean boundFlag;


}
