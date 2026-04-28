package com.swd.ljdw.function.pack.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.activity.Activity;

import java.util.List;


/**
 * IActivityService :  服务接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
public interface IActivityService extends IService<Activity> {



	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return Activity 对象
	 */
	Activity selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param activity 对象
	 * @return Activity
	 */
	Activity selectOne(Activity activity);

	/**
	 * 插入记录
	 *
	 * @param activity 对象
	 * @return int
	 */
	int insert(Activity activity);

	/**
	 * 修改记录
	 *
	 * @param activity 对象
	 * @return int
	 */
	int update(Activity activity);

	/**
	 * 批量插入
	 *
	 * @param activityList 对象列表
	 *
	 */
	void insertBatch(List<Activity> activityList);

	/**
	 * 批量更新
	 *
	 * @param activityList 对象列表
	 *
	 */
	void updateBatch(List<Activity> activityList);

	Activity selectActivity(Long activityId);

	/**
	 * 正在进行中的活动
	 * @return
	 */
	Activity selectActiviting();
}
