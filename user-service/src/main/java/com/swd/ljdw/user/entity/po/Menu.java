package com.swd.ljdw.user.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@ApiModel(description = "菜单")
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_menu")
@EqualsAndHashCode
public class Menu {

    @ApiModelProperty(value = "菜单id")
    @TableId(value = "menu_id", type = IdType.ASSIGN_ID)
    private Long menuId;

    @ApiModelProperty(value = "父级id")
    @TableField(value = "parent_id")
    private Long parentId;

    @ApiModelProperty(value = "菜单名称")
    @TableField(value = "name")
    private String name;

    @ApiModelProperty(value = "菜单类型")
    @TableField(value = "type")
    private Integer type;

    @ApiModelProperty(value = "菜单url")
    @TableField(value = "url")
    private String url;

    @ApiModelProperty(value = "菜单授权码")
    @TableField(value = "perms")
    private String perms;

    @ApiModelProperty(value = "菜单链路")
    @TableField(value = "trans")
    private String trans;

    @ApiModelProperty(value = "菜单图标")
    @TableField(value = "icon")
    private String icon;

    @ApiModelProperty(value = "排序号")
    @TableField(value = "sort")
    private Integer sort;

    @ApiModelProperty(value = "业务类型")
    @TableField(value = "business")
    private Integer business;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time")
    private Date updateTime;

}
