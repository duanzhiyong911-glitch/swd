package com.swd.ljdw.user.entity.pojo.query;

import io.swagger.annotations.ApiModelProperty;

public class RoleReq extends BaseReq {

    /**
     * 角色名称
     */
    @ApiModelProperty("角色名称")
    private String roleName;

    /**
     * 创建者ID
     */
    @ApiModelProperty("创建者ID")
    private Long createUserId;

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Long getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(Long createUserId) {
        this.createUserId = createUserId;
    }

    @Override
    public String toString() {
        return "RoleReq{" +
                "roleName='" + roleName + '\'' +
                ", createUserId=" + createUserId +
                '}';
    }
}
