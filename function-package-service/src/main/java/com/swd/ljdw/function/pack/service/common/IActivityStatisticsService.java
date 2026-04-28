package com.swd.ljdw.function.pack.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.activity.ActivityStatistics;

import java.util.List;

/**
 * IActivityStatisticsService :  服务接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
public interface IActivityStatisticsService extends IService<ActivityStatistics> {

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return ActivityStatistics 对象
	 */
	ActivityStatistics selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param activityStatistics 对象
	 * @return ActivityStatistics
	 */
	ActivityStatistics selectOne(ActivityStatistics activityStatistics);

	/**
	 * 插入记录
	 *
	 * @param activityStatistics 对象
	 * @return int
	 */
	int insert(ActivityStatistics activityStatistics);

	/**
	 * 修改记录
	 *
	 * @param activityStatistics 对象
	 * @return int
	 */
	int update(ActivityStatistics activityStatistics);

	/**
	 * 批量插入
	 *
	 * @param activityStatisticsList 对象列表
	 *
	 */
	void insertBatch(List<ActivityStatistics> activityStatisticsList);

	/**
	 * 批量更新
	 *
	 * @param activityStatisticsList 对象列表
	 *
	 */
	void updateBatch(List<ActivityStatistics> activityStatisticsList);

}
