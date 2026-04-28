package com.swd.ljdw.user.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SaasMenu {
    @ApiModelProperty("菜单id")
    private Long menuId;
    @ApiModelProperty("父级id")
    private Long parentId;
    @ApiModelProperty("菜单名称")
    private String menuName;
    @ApiModelProperty("菜单类型")
    private Integer type;
    @ApiModelProperty("菜单url")
    private String url;
    @ApiModelProperty("菜单授权码")
    private String perms;
    @ApiModelProperty("菜单链路")
    private String trans;
    @ApiModelProperty("菜单图标")
    private String icon;
    @ApiModelProperty("排序号")
    private Integer sort;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty("更新时间")
    private String updateTime;
}
