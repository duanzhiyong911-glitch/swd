package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.po.Menu;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @author zcone
 */
public interface MenuDao {

    void insert(Menu menu);

    void update(Menu menu);

    void delete(@Param("menuId") Long menuId);

    Menu getById(@Param("menuId") Long menuId);

    List<Menu> getAll();

    List<Menu> getByParentId(@Param("parentId") Long parentId);

    List<String> getMenuPermsByRoleId(@Param("roleId") Long roleId, @Param("business") Integer business);

    List<Menu> getMenuListByRoleId(@Param("roleId") Long roleId, @Param("business") Integer business);

    /**
     * 根据角色标识符获取菜单列表
     * @param rolePerm
     * @return
     */
    List<Menu> getMenuListByRolePerm(@Param("rolePerm") String rolePerm, @Param("business") Integer business);
    
    /**
     * 根据用户id获取菜单列表
     * @param employeeId
     * @return
     */
    Set<Menu> getMenuListByUserId(@Param("employeeId") Long employeeId, @Param("business") Integer business);

    List<Menu> getAllByType( @Param("types") List<Integer> types);

}
