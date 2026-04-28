package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.UserPermission;

import java.util.List;
import java.util.Map;

/**
 * App推送dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface UserPermissionDao {
	/**
	 * 添加
	 * @param userPermission
	 */
	void insert(UserPermission userPermission);
	
	/**
	 * 根据用户id查询
	 * @param params
	 * @return
	 */
	List<UserPermission> getByUserId(Long userId);
	
	/**
	 * 根据用id和用户权限类型查询
	 * @param params
	 * @return
	 */
	UserPermission getByUserIdAndUserPermissionType(Map<String,Object> params);
	
	/**
	 * 更新
	 * @param userPermission
	 */
	void update(UserPermission userPermission);
	
}