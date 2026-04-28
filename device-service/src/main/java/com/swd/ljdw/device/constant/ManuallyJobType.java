package com.swd.ljdw.device.constant;

import lombok.Getter;

/**
 * @description: 手动执行定时器的类型
 * @author: yanliang
 * @create: 2025-05-23 16:00
 **/

@Getter
public enum ManuallyJobType {

	MAU(0, "设备月活跃数据分析统计定时器"),
	WAU(1, "设备周活跃数据分析统计定时器"),
	DAU(2, "设备日活跃数量分析统计定时器"),
	WAIT(3, "设备待续费数量统计、客户待续费数量统计定时器"),
	SALE(4, "经销商销售设备统计定时器");

	private Integer jobType;

	private String desc;

	ManuallyJobType (Integer jobType, String desc) {

		this.jobType = jobType;
		this.desc    = desc;
	}
}
