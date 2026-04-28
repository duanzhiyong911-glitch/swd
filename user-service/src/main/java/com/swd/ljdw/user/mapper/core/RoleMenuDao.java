package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.po.RoleMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
public interface RoleMenuDao {

	void insert(RoleMenu roleMenu);

	void insertBatch(@Param("roleMenuList") List<RoleMenu> roleMenuList);

	void deleteByRoleId(@Param("roleId") Long roleId);

	List<RoleMenu> listAllRoleMenu();

}
