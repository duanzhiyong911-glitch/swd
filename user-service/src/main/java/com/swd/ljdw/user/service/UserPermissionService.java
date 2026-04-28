package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.UserPermission;

import java.util.List;

/**
 * 用户权限service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface UserPermissionService {  
	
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
	 * @param userId
	 * @param userPermissionType
	 * @return
	 */
	UserPermission getByUserIdAndUserPermissionType(Long userId,Integer userPermissionType);
	
	/**
	 * 更新
	 * @param userPermission
	 */
	void update(UserPermission userPermission);
	
	/**
	 * 设置用户权限开关
	 * @param userId
	 * @param openUserPermissionTypeIds
	 * @param closeUserPermissionTypeIds
	 */
	void setPermission(Integer userType,Long userId,Long targetUserId,List<Integer> openUserPermissionTypeIds,List<Integer> closeUserPermissionTypeIds);
	
}  