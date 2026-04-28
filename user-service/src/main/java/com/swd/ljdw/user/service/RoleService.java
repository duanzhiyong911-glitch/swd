package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.RoleQueryDto;
import com.swd.ljdw.user.entity.dto.RoleSaveDto;
import com.swd.ljdw.user.entity.dto.RoleUpdateDto;
import com.swd.ljdw.user.entity.dto.res.role.EnterpriseRoleResDto;
import com.swd.ljdw.user.entity.dto.res.role.GetRoleMenuResDto;
import com.swd.ljdw.user.entity.po.Role;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.vo.EntTypeSuperAdminRoleVo;
import com.swd.ljdw.user.entity.vo.RoleVo;

import java.util.List;

/**
 * @author zcone
 */
public interface RoleService {
	
	/**
	 * 新增角色
	 * @param saveDto 新增角色入参
	 * @param user 登录用户
	 */
	void save(RoleSaveDto saveDto, TokenUser user);

	/**
	 * 更新角色
	 * @param updateDto 更新角色入参
	 * @param user 登录用户
	 */
	void update(RoleUpdateDto updateDto, TokenUser user);
	
	/**
	 * 逻辑删除角色
	 * @param roleId 角色id
	 */
	void delete(Long roleId);

	/**
	 * 根据角色id查询
	 * @param roleId 角色id
	 * @return Role
	 */
	Role getByRoleId(Long roleId);

	/**
	 * 查询角色列表
	 * @param queryDto 查询角色入参
	 * @return List<Role>
	 */
	List<Role> getList(RoleQueryDto queryDto);

    List<RoleVo> getRoleList(String queryStr, Long roleId);

	JsonResult<List<EnterpriseRoleResDto>> getEnterpriseRoleList(Integer pageIndex, Integer pageSize);

	List<GetRoleMenuResDto> getRoleMenuList(Long roleId, Integer business);

    Long getRoleId(Long employeeId);

    List<EntTypeSuperAdminRoleVo> getSuperAdminListOfEntType(Integer buzType, String lang);

	List<RoleVo> listAllRole();
}
