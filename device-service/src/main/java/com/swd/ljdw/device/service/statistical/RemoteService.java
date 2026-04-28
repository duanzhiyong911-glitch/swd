package com.swd.ljdw.device.service.statistical;

import java.util.Date;
import java.util.List;

public interface RemoteService {

	/**
	 * 获取筛选出本月有流量使用情况的iccIds
	 * @param iccIds 查询目标iccIds
	 * @param month 本月日期时间
	 * @return 筛选出本月有流量使用情况的iccIds
	 */
	List<String> getDataUsageIccIds (List<String> iccIds, Date month);
}
