package com.swd.ljdw.user.entity.pojo;

import lombok.Data;

/**
 * 轨迹分享
 * @author Leon 
 * 2018年8月6日 上午11:11:05
 */
@Data
public class HistoryShare {
	private String shareNO;
	private Integer fkIdType;
	private Long fkId;
	private String name;
	private Integer timeZone;
	private String lang;
	private Long carId;
	private Integer hours;
	private String createTime;
	private String startTime;
	private String endTime;
	private String remark;
	private Integer shareState;
	private String shareUrl;
	private Integer shareType;
}
