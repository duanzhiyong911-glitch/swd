package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.pojo.statussta.AccGroupByCarState;
import com.swd.ljdw.device.entity.po.AccHistory;
import java.util.List;
import java.util.Map;

/**
 * Acc历史dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface AccHistoryDao {
	
	/**
	 * Acc历史
	 * @param params
	 * @return
	 */
	List<AccHistory> query(Map<String,Object> params);

	/**
	 * Acc历史
	 * @param params
	 * @return
	 */
	List<AccHistory> queryByEntId(Map<String,Object> params);
	
	/**
	 * 查询告警总数
	 * @param params
	 * @return
	 */
	Integer queryCount(Map<String,Object> params);

	/**
	 * imei、状态分组统计
	 * @param params
	 * @return
	 */
	List<AccGroupByCarState> staByCar(Map<String,Object> params);

	void insertBatch(Map<String,Object> params);

	/**
	 * 查询告警总数
	 * @param params
	 * @return
	 */
	Integer queryCountByImeiList(Map<String,Object> params);

	/**
	 * 查询告警总数
	 * @param params
	 * @return
	 */
	Long sumAccTotalTimeByImeiList(Map<String,Object> params);

	/**
	 * 查询告警总数
	 * @param params
	 * @return
	 */
	Integer queryCountByEntId(Map<String,Object> params);

	/**
	 * 查询告警总数
	 * @param params
	 * @return
	 */
	Long sumAccTotalTimeByEntId(Map<String,Object> params);


}