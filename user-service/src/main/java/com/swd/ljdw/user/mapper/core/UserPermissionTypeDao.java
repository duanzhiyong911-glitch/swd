package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.UserPermissionType;

import java.util.List;

/**
 * 用户权限类型dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface UserPermissionTypeDao {
	
	/**
	 * 查询所有
	 * @return
	 */
	List<UserPermissionType> getAll();
	
}