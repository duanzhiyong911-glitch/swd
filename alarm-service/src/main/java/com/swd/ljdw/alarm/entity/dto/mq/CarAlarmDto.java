package com.swd.ljdw.alarm.entity.dto.mq;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 车辆告警
 * @author Leon
 * 2017年10月14日 下午5:49:00
 */
@Data
public class CarAlarmDto {
	/**告警id*/
	private String alarmId;
	/**归属id类型，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id*/
	private Integer fkIdType;
	/**归属id*/
	private Long fkId;
	/**车辆id*/
	private Long carId;
	/**设备名称*/
	private String machineName;
	/**告警类型*/
	private Integer alarmType;
	/**告警时间*/
	private String alarmTime;
	/**定位时间*/
	private String pointTime;
	/**速度*/
	private BigDecimal speed;
	//限速
	private BigDecimal speedLimit;
	/**方向*/
	private Integer dir;
	/**定位方式*/
	private Integer pointType;
	/**经度*/
	private Double lon;
	/**纬度*/
	private Double lat;
	/**是否已经读*/
	private Boolean isRead;
	/**备注*/
	private String remark;
	/**
	 * 附件批次id
	 */
	private String attachmentBatchId;
	/**
	 * 扩展字段
	 */
	private String extData;
}
