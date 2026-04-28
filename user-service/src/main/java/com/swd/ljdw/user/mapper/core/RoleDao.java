package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.dto.res.role.EnterpriseRoleResDto;
import com.swd.ljdw.user.entity.dto.res.role.GetRoleMenuResDto;
import com.swd.ljdw.user.entity.po.Role;
import com.swd.ljdw.user.entity.vo.RoleVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
public interface RoleDao {

	/**
	 * 新增角色
	 * @param role 角色
	 */
	void insert(@Param("role") Role role);

	/**
	 * 更新角色
	 * @param role 角色
	 */
	void update(Role role);
	
	/**
	 * 根据角色id删除
	 * @param roleId 角色id
	 */
	void delete(@Param("roleId") Long roleId);

	/**
	 * 根据角色id查询
	 * @param roleId 角色id
	 * @return Role
	 */
	Role getByRoleId(@Param("roleId") Long roleId);

	/**
	 * 根据角色名称和创建人id查询
	 * @param roleName 角色名称
	 * @param userId 用户id
	 * @return Role
	 */
	Role getByRoleName(@Param("roleName") String roleName, @Param("userId") Long userId);

	/**
	 * 查询角色列表
	 * @param startTime 开始时间
	 * @param endTime 结束时间
	 * @param offset 页码
	 * @param pageSize 页数大小
	 * @return List<Role>
	 */
	List<Role> getList(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    List<RoleVo> getRoleList(@Param("queryStr") String queryStr, @Param("roleId") Long roleId, @Param("rolePerms") List<String> rolePerms, @Param("entId") Long entId);

	Integer countEnterpriseRoleList(@Param("entId") Long entId, @Param("roleId") Long roleId, @Param("rolePerms") List<String> rolePerms);
    List<EnterpriseRoleResDto> getEnterpriseRoleList(@Param("entId") Long entId,
													 @Param("roleId") Long roleId,
													 @Param("offset") Integer offset,
													 @Param("pageSize") Integer pageSize,
													 @Param("rolePerms") List<String> rolePerms);

	List<GetRoleMenuResDto> getRoleMenuList(@Param("roleId") Long roleId, @Param("business") Integer business);

    Long getRoleId(@Param("employeeId") Long employeeId);

    List<RoleVo> getListByRoleIds(@Param("list") List<Long> roleIdList);

	List<RoleVo> listAllRole();
}
