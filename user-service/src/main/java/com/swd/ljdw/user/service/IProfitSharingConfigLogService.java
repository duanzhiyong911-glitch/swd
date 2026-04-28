package com.swd.ljdw.user.service;


import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLog;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLogDTO;

import java.util.List;

/**
 * IProfitSharingConfinLogService : 分账配置日志表 服务接口
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
public interface IProfitSharingConfigLogService {


	/**
	 * 分页查询，这里传输的实体时po，根据需要自行修改
	 *
	 * @param pageNo        页码
	 * @param pageSize      行数
	 * @param profitSharingConfigLog 实例类
	 * @return page
	 */
	PageVO<ProfitSharingConfigLogDTO> selectPage(int pageNo, int pageSize, ProfitSharingConfigLog profitSharingConfigLog);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return ProfitSharingConfinLog 对象
	 */
	ProfitSharingConfigLogDTO selectById(Long id);

	/**
	 * 插入记录
	 *
	 * @param profitSharingConfigLog 对象
	 * @return int
	 */
	int insert(ProfitSharingConfigLog profitSharingConfigLog);

	/**
	 * 批量插入
	 *
	 * @param profitSharingConfigLogList 对象列表
	 *
	 */
	void insertBatch(List<ProfitSharingConfigLog> profitSharingConfigLogList);

	/**
	 * 批量删除
	 *
	 * @param ids 对象id列表
	 *
	 */
	void deleteBatchIds(List<Long> ids);
}
