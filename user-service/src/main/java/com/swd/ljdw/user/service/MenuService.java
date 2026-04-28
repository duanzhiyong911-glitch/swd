package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.MenuDelDto;
import com.swd.ljdw.user.entity.dto.MenuSaveDto;
import com.swd.ljdw.user.entity.dto.MenuUpdateDto;
import com.swd.ljdw.user.entity.dto.req.MenuTreeReq;
import com.swd.ljdw.user.entity.po.Menu;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.vo.MenuTreeVo;
import com.swd.ljdw.user.entity.vo.MenuVo;

import java.util.List;

/**
 * @author zcone
 */
public interface MenuService {

    /**
     * 新增菜单
     * @param saveDto 新增菜单入参
     */
    void save(MenuSaveDto saveDto);

    /**
     * 更新菜单
     * @param updateDto 更新菜单入参
     */
    void update(MenuUpdateDto updateDto);

    /**
     * 删除菜单
     * @param delDto 删除菜单入参
     * @param user 登录用户
     */
    void delete(MenuDelDto delDto, User user);

    /**
     * 根据id查询菜单
     * @param menuId 菜单id
     * @return Menu
     */
    MenuVo getById(Long menuId);

    List<MenuVo> list();

    List<Menu> getByParentId(Long parentId);

    List<MenuVo> getRoleMenuByUser(TokenUser user);

    List<String> getMenuPermsByRoleId(Long roleId, Integer clientType);

    List<MenuTreeVo> getMenuTree(MenuTreeReq req);

    /**
     * 获取帮助中心菜单树（过滤后）
     * @param req 请求参数
     * @return 过滤后的菜单树
     */
    List<MenuTreeVo> getMenuTreeForHelpCenter(MenuTreeReq req);
}
