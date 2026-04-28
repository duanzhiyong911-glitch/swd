package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xJh
 * @since  2026/1/20
 **/
@Data
public class MenuTreeVo {
    @ApiModelProperty(value = "菜单id")
    private Long menuId;

    @ApiModelProperty(value = "父级id")
    private Long parentId;

    @ApiModelProperty(value = "菜单名称（翻译后）")
    private String name;

    @ApiModelProperty(value = "菜单名称（翻译前）")
    private String orgName;

    @ApiModelProperty(value = "子菜单列表")
    private List<MenuTreeVo> children = new ArrayList<>();
}
