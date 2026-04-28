package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.UserPermissionType;

import java.util.List;

/**
 * 用户权限类型service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface UserPermissionTypeService {  
	
	/**
	 * 查询所有
	 * @return
	 */
	List<UserPermissionType> getAll();
	
}  