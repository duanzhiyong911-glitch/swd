package com.swd.ljdw.function.pack.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.activity.BuriedScene;

import java.util.List;

/**
 * IBuriedSceneService :  服务接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
public interface IBuriedSceneService extends IService<BuriedScene>{

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return BuriedScene 对象
	 */
	BuriedScene selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param buriedScene 对象
	 * @return BuriedScene
	 */
	BuriedScene selectOne(BuriedScene buriedScene);

	/**
	 * 插入记录
	 *
	 * @param buriedScene 对象
	 * @return int
	 */
	int insert(BuriedScene buriedScene);

	/**
	 * 修改记录
	 *
	 * @param buriedScene 对象
	 * @return int
	 */
	int update(BuriedScene buriedScene);

	/**
	 * 批量插入
	 *
	 * @param buriedSceneList 对象列表
	 *
	 */
	void insertBatch(List<BuriedScene> buriedSceneList);

	/**
	 * 批量更新
	 *
	 * @param buriedSceneList 对象列表
	 *
	 */
	void updateBatch(List<BuriedScene> buriedSceneList);

    BuriedScene selectScene(Long activityId, Integer layoutTypeWindow, Integer windowType);
}
