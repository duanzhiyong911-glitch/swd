package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.po.UserRole;

import java.util.List;

/**
 * @author zcone
 */
public interface UserRoleService {

	/**
	 * 新增用户角色关联关系
	 * @param userRole 用户角色
	 */
	void insert(UserRole userRole);

	/**
	 * 批量新增用户角色关联关系
	 * @param userRoleList 用户角色列表
	 */
	void saveBatch(List<UserRole> userRoleList);

	/**
	 * 批量新增用户角色关联关系
	 * @param userRoleList 用户角色列表
	 */
	List<UserRole> listByRoleIds(List<Long> roleIdList, Long entId);

	/**
	 * 根据用户id删除
	 * @param userId 用户id
	 */
	void deleteByUserId(Long userId);

	/**
	 * 根据用户id查询
	 * @param userId 用户id
	 * @return List<UserRole>
	 */
	List<UserRole> getByUserId(Long userId);

	/**
	 * 根据用户id查询
	 * @param userId 用户id
	 * @return List<UserRole>
	 */
	List<UserRole> getByRoleId(Long roleId);

	/**
	 * 获取角色id
	 * @param userId 用户id
	 * @return Long
	 */
	Long getRoleId(Long userId);

	List<UserRole> getByUserIdList(String userIdList);

    void update(Long roleId, Long employeeId);
}
