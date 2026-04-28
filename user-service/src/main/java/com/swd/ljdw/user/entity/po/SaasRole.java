package com.swd.ljdw.user.entity.po;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SaasRole {
    @ApiModelProperty("角色id")
    private Long roleId;
    @ApiModelProperty("角色名称")
    private String roleName;
    @ApiModelProperty("角色标识符")
    private String rolePerm;
    @ApiModelProperty("数据权限")
    private Integer dataPerm;
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("逻辑删除 1 是 0 否")
    private Integer deleted;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty("创建id")
    private String createUser;
    @ApiModelProperty("更新时间")
    private String updateTime;
    @ApiModelProperty("修改人id")
    private Long updateUser;

}
