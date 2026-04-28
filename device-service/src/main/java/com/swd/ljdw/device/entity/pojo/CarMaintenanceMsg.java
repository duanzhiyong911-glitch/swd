package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.io.Serializable;

/**
 * 里程保养消息
 *
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
@Data
public class CarMaintenanceMsg implements Serializable {


	private static final long serialVersionUID = 8861415311698793140L;
	/**
	 * pk
	 */
	private String maintainMsgId;
	/**
	 * 车辆编号
	 */
	private Long carId;
	/**
	 * 设备名称
	 */
	private String machineName;
	/**
	 * 归属id，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id
	 */
	private Long fkId;
	/**
	 * 归属id类型，
	 */
	private Integer fkIdType;
	/**
	 * $column.comments
	 */
	private String createTime;
	/**
	 * 0 已读
	 */
	private Boolean readFlag;
	/**
	 * 备注
	 */
	private String remark;
	/**
	 * 提醒状态 1：首次达到100km， 2： 达到指定里程， 3：邮箱设定前3天，4到达邮箱指定日期
	 */
	private Integer state;
	/**当前里程*/
	private Integer mileages;

	/**保养日期*/
	private String nextTime;
	/**保养里程*/
	private Integer nextMileage;
}
