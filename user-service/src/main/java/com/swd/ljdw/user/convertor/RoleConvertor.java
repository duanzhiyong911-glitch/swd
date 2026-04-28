package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.RoleSaveDto;
import com.swd.ljdw.user.entity.po.Role;
import com.swd.ljdw.user.entity.vo.EntTypeSuperAdminRoleVo;
import com.swd.ljdw.user.entity.vo.RoleVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface RoleConvertor {

    RoleConvertor INSTANCE = Mappers.getMapper(RoleConvertor.class);

    Role saveDtoToPo(RoleSaveDto saveDto);

    RoleVo poToVo(Role role);

    List<RoleVo> poListToVoList(List<Role> roleList);

    EntTypeSuperAdminRoleVo roleVoToEntTypeSuperAdminRoleVo(RoleVo roleVo);
}
