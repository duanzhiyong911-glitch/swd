package com.swd.ljdw.device.entity.dto;

import lombok.Data;

/**
 * 车辆分组统计
 * @author Leon 
 * 2018年12月25日 上午9:50:36
 */
@Data
public class CarGroupStatDto {
	/** 车辆分组id */
	private Integer carGroupId;
	/** 总数 */
	private Integer allCount=0;
	/** 在线数量 */
	private Integer onlineCount=0;
	/** 离线数量 */
	private Integer offlineCount=0;
	/** 未用数量 */
	private Integer notActiveCount=0;
}
