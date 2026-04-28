package com.swd.ljdw.alarm.entity.po;

import lombok.Data;
import lombok.ToString;

/**
 * 用户消息
 * @author Leon 
 * 2017年10月14日 下午5:49:00
 */
@Data
@ToString
public class UserMsg {
	/** 消息id */
	private String msgId;
	/** 用户类型 */
	private Integer fkIdType;
	/** 用户id */
	private Long fkId;
	/** 车辆id */
	private Long carId;
	/** 设备名称 */
	private String machineName;

	/** 消息类型
	 * 0：系统消息，  1：指令，  2：录音
	 *
	 */
	private Integer msgType;
	/** 消息时间 */
	private String msgTime;
	/** 标题 */
	private String title;
	/** 内容 */
	private String content;
	/** 扩展字段 */
	private String extData;
	/** 备注 */
	private String remark;
	/** 备注 */
	private Boolean isRead;

}
