package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.user.entity.po.RoleMenu;
import com.swd.ljdw.user.mapper.core.RoleMenuDao;
import com.swd.ljdw.user.service.RoleMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zcone
 */
@Service
public class RoleMenuServiceImpl implements RoleMenuService {

    @Resource
    private RoleMenuDao roleMenuDao;

    @Override
    public void save(Long roleId, List<Long> menuIds, Integer clientType) {
        if (CollUtil.isEmpty(menuIds)) {
            return;
        }
        List<RoleMenu> roleMenuList = new ArrayList<>();
        for (Long menuId : menuIds) {
            RoleMenu roleMenu = new RoleMenu();
            roleMenu.setId(IdUtil.getSnowflakeNextId());
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            roleMenuList.add(roleMenu);
        }
        roleMenuDao.insertBatch(roleMenuList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long roleId, List<Long> menuIds, Integer clientType) {
        save(roleId, menuIds, clientType);
    }

    @Override
    public void deleteByRoleId(Long roleId) {
        roleMenuDao.deleteByRoleId(roleId);
    }

    @Override
    public List<RoleMenu> listAllRoleMenu(){
        return roleMenuDao.listAllRoleMenu();
    }

}
