package com.swd.ljdw.user.service;



import com.swd.ljdw.user.entity.dto.req.role.SaasRoleDTO;
import com.swd.ljdw.user.entity.po.SaasMenu;
import com.swd.ljdw.user.entity.po.SaasRole;
import com.swd.ljdw.user.entity.vo.SaasRoleMenuVo;

import java.util.List;


public interface SaasRoleService {

    public List<SaasRole> getRole(SaasRoleDTO saasRoleDTO);

    List<SaasMenu> getMenuList();

    SaasRoleMenuVo getRoleMenuList(Long roleId);

}
