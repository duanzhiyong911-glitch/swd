package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class SaasRoleMenuVo {
    @ApiModelProperty("角色名称")
    private String roleName;
    @ApiModelProperty("角色标识符：agent表示经销商，serviceProvider表示服务商")
    private String rolePerm;
    @ApiModelProperty("角色id")
    private Long roleId;
    @ApiModelProperty("角色菜单列表")
    private List<SaasRoleMenu> saasRoleMenuList;
}
