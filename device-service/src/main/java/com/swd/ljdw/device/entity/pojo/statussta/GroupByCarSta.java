package com.swd.ljdw.device.entity.pojo.statussta;

import lombok.Data;
import lombok.ToString;

/**
 * 统计总览数据
 * @author Leon 
 * 2017年10月29日 下午4:28:55
 */
@Data
@ToString
public class GroupByCarSta {
	/** imei */
	private String imei;
	/** 里程数 */
	private Integer mileage;
	/** 停留次数 */
	private Integer stopCount;
	/** 超速次数 */
	private Integer overSpeedCount;
}
