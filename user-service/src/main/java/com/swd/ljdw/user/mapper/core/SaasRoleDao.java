package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.dto.req.role.SaasRoleDTO;
import com.swd.ljdw.user.entity.po.SaasRole;
import com.swd.ljdw.user.entity.vo.SaasRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Mapper
public interface SaasRoleDao {


    List<SaasRole> getRoleList(SaasRoleDTO saasRoleDTO);

    List<SaasRoleMenu> getSaasMenuList(@Param("roleId")Long roleId);

    SaasRole getById(@Param("roleId") Long roleId);

}
