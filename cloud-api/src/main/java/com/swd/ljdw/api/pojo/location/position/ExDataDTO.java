package com.swd.ljdw.api.pojo.location.position;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 位置
 * @author Leon 
 * 2017年8月18日 下午6:58:55
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExDataDTO {
	/** 定位时间 */
	private String pointDt;
	/** 累计里程 */
	private Integer mileage;
	/** 电压v：毫伏 */
	private Integer voltage;
	/** 电量百分比power */
	private Integer power;
	/** 温度 t：摄氏度*/
	private Integer temperature0;
	/** 温度 t：摄氏度1*/
	private Integer temperature1;
	/** 温度 t：摄氏度2*/
	private Integer temperature2;
	/** 温度 t：摄氏度3*/
	private Integer temperature3;
	/** 主油箱剩余油量ov*/
	private Integer oil;
	/** ACC状态s*/
	private Integer accStatus;
	/** 状态时间st(GMT)*/
	private String statusTime;
	/**电阻值*/
	private Integer resistance;
	/** 备注 */
	private String remark;

	private Integer tempCount;
	/**
	 * 车门状态 0:关 1:开
	 */
	private Integer doorStatus;
	/**
	 * 空调状态 0:关 1:开
	 */
	private Integer acStatus;
	/**
	 * 手机定位-信号强度
	 */
	private Double signalStrength;
	/**
	 * 手机定位-步数
	 */
	private Integer stepNumber;
	/**
	 * 手机定位-登录token
	 */
	private String token;

}
