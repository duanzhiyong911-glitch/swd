package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.po.PosLogWashLog;

import java.util.List;
import java.util.Map;

/**
 * POS日志清洗记录Service
 * @author AI Assistant
 * 2025年1月20日
 */
public interface PosLogWashLogService {

	/**
	 * 更新状态
	 * @return 是否成功
	 */
	boolean updateStatus(PosLogWashLog posLogWashLog);

	/**
	 * 批量更新状态
	 * @param ids ID列表
	 * @param status 状态
	 * @return 是否成功
	 */
	boolean batchUpdateStatus(List<Long> ids, Integer status);

	/**
	 * 根据最后ID分页查询待处理的记录
	 * @param lastId 最后处理的ID（首次为0）
	 * @param limit 限制数量
	 * @return POS日志清洗记录列表
	 */
	List<PosLogWashLog> getPendingRecordsAfterId(Long lastId, int limit);



	/**
	 * 根据批次号和批次大小分页查询待处理的记录
	 * @param batchNum 批次号（从1开始）
	 * @param batchSize 批次大小
	 * @return POS日志清洗记录列表
	 */
	List<PosLogWashLog> getPendingRecordsByBatch(Integer batchNum, Integer batchSize);

}
