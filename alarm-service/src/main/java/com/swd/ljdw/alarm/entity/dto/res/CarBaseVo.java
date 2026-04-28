package com.swd.ljdw.alarm.entity.dto.res;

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
	/** 用户id */
	private Long userId;
	/** 平台到期时间 */
	private String platformTime;
	/** 用户到期时间 */
	private String serviceTime;

	/** 设备名称 */
	private String machineName;

	/** imei */
	private String imei;

	private Long expireDay;

	/** 所属客户名称 */
	private String name;
	
	private String entName;
	
	private Long entId;

//	private String activeTime;
//
//	private Integer machineType;
//
//	private Integer serviceState;
//
//	/**业务字段： 是否绑定围栏*/
//	private Boolean boundFlag;

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("CarBaseVo{");
		sb.append("carId=").append(carId);
		sb.append(", userId=").append(userId);
		sb.append(", platformTime='").append(platformTime).append('\'');
		sb.append(", serviceTime='").append(serviceTime).append('\'');
		sb.append(", machineName='").append(machineName).append('\'');
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", expireDay=").append(expireDay);
		sb.append('}');
		return sb.toString();
	}
}
