package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.alarm.entity.po.PosLogWashLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * POS日志清洗记录Mapper
 * @author AI Assistant
 * 2025年1月20日
 */
@Mapper
public interface PosLogWashLogMapper extends BaseMapper<PosLogWashLog> {

	/**
	 * 批量更新状态
	 * @param ids ID列表
	 * @param status 状态
	 * @param updateTime 更新时间
	 */
	void batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status, @Param("updateTime") String updateTime);

	/**
	 * 根据最后ID分页查询待处理的记录
	 * @param lastId 最后处理的ID（首次为0）
	 * @param limit 限制数量
	 * @return POS日志清洗记录列表
	 */
	List<PosLogWashLog> getPendingRecordsAfterId(@Param("lastId") Long lastId, @Param("limit") int limit);

	/**
	 * 根据批次号和批次大小分页查询待处理的记录
	 * @param offset 偏移量
	 * @param batchSize 批次大小
	 * @return POS日志清洗记录列表
	 */
	List<PosLogWashLog> getPendingRecordsByBatch(@Param("offset") Integer offset, @Param("batchSize") Integer batchSize);

}
