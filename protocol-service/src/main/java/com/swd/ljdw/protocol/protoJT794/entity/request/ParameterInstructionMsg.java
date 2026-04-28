package com.swd.ljdw.protocol.protoJT794.entity.request;

import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import lombok.Data;

/**
 * 参数指令
 * @author lrg
 */
@Data
public class ParameterInstructionMsg {
	private PackageData pkgData;

	private String imei;


	/**
	 * 电量
	 */
	private String power;


	/**
	 * 充电状态
	 */
	private String chargingStatus;

	/**
	 * 运动状态 0静止 1运动
	 */
	private String movingStatus;

	/**
	 * 运动累计时间
	 */
	private String movingTime;
}
