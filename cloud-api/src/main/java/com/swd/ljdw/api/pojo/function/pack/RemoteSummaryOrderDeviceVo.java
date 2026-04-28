package com.swd.ljdw.api.pojo.function.pack;

import lombok.Data;

import java.util.Map;

/**
 * @description: 统计订单已续费设备数量
 * @author: yanliang
 * @create: 2025-10-15 18:17
 **/
@Data
public class RemoteSummaryOrderDeviceVo {


	/**
	 * 按企业ID分组的已续费设备数量
	 */
	private Map<Long, Integer> groupByEntId;


	/**
	 * 总续费设备数量
	 */
	private Integer totalDevice;

}
