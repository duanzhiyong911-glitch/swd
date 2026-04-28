package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.po.RoleMenu;

import java.util.List;

/**
 * @author zcone
 */
public interface RoleMenuService {

    /**
     * 新增角色菜单关联关系
     * @param roleId 角色id
     * @param menuIds 菜单id列表
     * @param clientType 客户端类型：1.PC 2.APP
     */
    void save(Long roleId, List<Long> menuIds, Integer clientType);

    /**
     * 更新角色菜单关联关系
     * @param roleId 角色id
     * @param menuIds 菜单id列表
     * @param clientType 客户端类型：1.PC 2.APP
     */
    void update(Long roleId, List<Long> menuIds, Integer clientType);

    /**
     * 根据角色id删除
     * @param roleId 角色id
     */
    void deleteByRoleId(Long roleId);

    /**
     * 查询所有角色菜单表
     */
    List<RoleMenu> listAllRoleMenu();

}
