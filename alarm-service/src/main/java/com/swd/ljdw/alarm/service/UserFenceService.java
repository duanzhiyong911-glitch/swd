package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.po.UserFence;

import java.util.List;

/**
 * 用户电子围栏service
 * @author Leon
 * 2018年8月9日 下午9:28:15
 */
public interface UserFenceService {  
	/**
	 * 添加
	 * @param userFence
	 * @return
	 */
	Integer insert(UserFence userFence);
	
	/**
	 * 添加和同步
	 * @param userFence
	 * @return
	 */
	Integer insertAndSyn(UserFence userFence);
	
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
	 * 更新同步
	 * @param userFence
	 */
	void updateAndSyn(UserFence userFence);
	
	/**
	 * 删除
	 * @param userFenceId
	 */
	void del(Integer userFenceId);
	
	/**
	 * 删除和同步
	 * @param userFenceId
	 */
	void delAndSyn(Integer userFenceId);
	
	/**
	 * 根据用户id分页查询总数
	 * @param userId
	 * @return
	 */
	Integer queryByUserIdPageCount(Long userId);
	
	/**
	 * 根据用户id分页查询
	 * @param userId
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<UserFence> queryByUserIdPage(Long userId,Integer rowCount, Integer pageNO);
	
}  