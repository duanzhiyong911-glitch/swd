package com.swd.ljdw.user.entity.pojo.query;

import io.swagger.annotations.ApiModelProperty;

/**
 * 虚拟账号 查询参数
 * @author: saiuna
 * @Date: 2020/9/11  19:01
 */
public class UserFicReq extends BaseReq {

    /** 用户名称 */
    @ApiModelProperty(value = "用户名称")
    private String name;

    /**
     * 角色编号
     */
    @ApiModelProperty(value = "角色编号")
    private Long roleId;

    @ApiModelProperty(value = "角色名称")
    private String roleName;

    /** 是否可用 */
    @ApiModelProperty(value = "是否可用")
    private Boolean available;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }


    @Override
    public String toString() {
        return "UserFicReq{" +
                "name='" + name + '\'' +
                ", roleId=" + roleId +
                '}';
    }
}
