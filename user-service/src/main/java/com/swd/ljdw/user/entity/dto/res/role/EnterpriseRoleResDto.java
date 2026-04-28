package com.swd.ljdw.user.entity.dto.res.role;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/2/27
 */
@Data
@ApiModel("企业角色统计列表响应实体")
public class EnterpriseRoleResDto {
    @ApiModelProperty("角色id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long roleId;
    @ApiModelProperty("角色名称")
    private String roleName;
    @ApiModelProperty("描述")
    private String remark;
    @ApiModelProperty("角色名称翻译码")
    private Integer roleNameTranscode;
    @ApiModelProperty("描述翻译码")
    private Integer remarkTranscode;
    @ApiModelProperty("企业内对应角色成员数量")
    private Integer count;
    @ApiModelProperty("是否是超级管理员 1：是 0：否")
    private Integer superAdmin;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty("更新时间")
    private String updateTime;
    @ApiModelProperty("app菜單ID")
    private List<Long> appMenuIdList;
    @ApiModelProperty("pc菜单ID")
    private List<Long> pcMenuIdList;

}
