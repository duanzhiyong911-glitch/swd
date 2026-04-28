package com.swd.ljdw.alarm.mapper.core;


import com.swd.ljdw.alarm.entity.po.UserFence;

import java.util.List;
import java.util.Map;

/**
 * 用户电子围栏dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface UserFenceMapper {
	/**
	 * 添加
	 * @param userFence
	 * @return
	 */
	Integer insert(UserFence userFence);
	
	/**
	 * 根据用户id查询
	 * @param userId
	 * @return
	 */
	List<UserFence> getByUserId(Long userId);
	
	/**
	 * 根据id查询
	 * @param userFenceId
	 * @return
	 */
	UserFence getById(Integer userFenceId);
	
	/**
	 * 更新
	 * @param userFence
	 */
	void update(UserFence userFence);
	
	/**
	 * 删除
	 * @param userFenceId
	 */
	void del(Integer userFenceId);
	
	/**
	 * 根据用户id分页查询总数
	 * @param params
	 * @return
	 */
	Integer queryByUserIdPageCount(Map<String,Object> params);
	
	/**
	 * 根据用户id分页查询
	 * @param params
	 * @return
	 */
	List<UserFence> queryByUserIdPage(Map<String,Object> params);
	
}