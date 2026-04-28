package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.po.UserRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
public interface UserRoleDao {

	/**
	 * 新增用户角色关联关系
	 * @param userRole 用户角色
	 */
	void insert(UserRole userRole);

	/**
	 * 批量新增用户角色关联关系
	 * @param userRoleList 用户角色列表
	 */
	void insertBatch(@Param("userRoleList") List<UserRole> userRoleList);

	/**
	 * 根据用户id删除
	 * @param userId 用户id
	 */
	void deleteByUserId(@Param("userId") Long userId);

	/**
	 * 根据用户id查询
	 * @param userId 用户id
	 * @return List<UserRole>
	 */
	List<UserRole> getByUserId(@Param("userId") Long userId);

	/**
	 * 根据用户id查询角色id
	 * @param userId 用户id
	 * @return Long
	 */
	Long getRoleId(@Param("userId") Long userId);

	/**
	 * 批量根据用户id查询列表
	 * @param userIdList 用户id列表
	 * @return List<UserRole>
	 */
	List<UserRole> getByUserIdList(@Param("userIdList") String userIdList);

    void update(@Param("roleId") Long roleId, @Param("userId") Long userId);

	List<UserRole> getByRoleId(@Param("roleId") Long roleId);

	List<UserRole> listByRoleIds(@Param("roleIdList")List<Long> roleIdList, @Param("entId")Long entId);
}
