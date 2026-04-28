package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统计总览数据
 * @author Leon 
 * 2017年10月29日 下午4:28:55
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccGroupByCarSta {
	/** 设备id */
	private Long carId;
	/** 设备名称 */
	private String machineName;
	/** Acc打开时间 */
	private Integer accOnCount;
	/** Acc关闭时间 */
	private Integer accOffCount;
}
