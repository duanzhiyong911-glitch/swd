package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.entity.dto.req.role.SaasRoleDTO;
import com.swd.ljdw.user.entity.po.SaasMenu;
import com.swd.ljdw.user.entity.po.SaasRole;
import com.swd.ljdw.user.entity.vo.SaasRoleMenu;
import com.swd.ljdw.user.entity.vo.SaasRoleMenuVo;
import com.swd.ljdw.user.mapper.core.SaasMenuDao;
import com.swd.ljdw.user.mapper.core.SaasRoleDao;
import com.swd.ljdw.user.service.SaasRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SaasRoleServiceImpl implements SaasRoleService {
    @Autowired
    private SaasRoleDao saasRoleMapper;
    @Autowired
    private SaasMenuDao saasMenuMapper;

    @Override
    public List<SaasRole> getRole(SaasRoleDTO saasRoleDTO) {
        if (saasRoleDTO == null){
            throw new NullPointerException();
        }
        Integer pageNo = saasRoleDTO.getPageNo();
        Integer pageSize = saasRoleDTO.getPageSize();
        if (pageNo != null && pageSize != null){
            saasRoleDTO.setRowIndex((pageNo - 1) * pageSize);
            saasRoleDTO.setRowCount(pageSize);
        }
        return saasRoleMapper.getRoleList(saasRoleDTO);
    }

    @Override
    public List<SaasMenu> getMenuList() {
        return saasMenuMapper.getMenuList();
    }

    @Override
    public SaasRoleMenuVo getRoleMenuList(Long roleId) {
        SaasRole saasRole = saasRoleMapper.getById(roleId);
        if (saasRole == null){
            return null;
        }
        SaasRoleMenuVo saasRoleMenuVo = new SaasRoleMenuVo();
        saasRoleMenuVo.setRoleId(saasRole.getRoleId());
        saasRoleMenuVo.setRoleName(saasRole.getRoleName());
        saasRoleMenuVo.setRolePerm(saasRole.getRolePerm());
        List<SaasRoleMenu> saasMenuList = saasRoleMapper.getSaasMenuList(roleId);
        saasRoleMenuVo.setSaasRoleMenuList(saasMenuList);
        return saasRoleMenuVo;
    }
}
