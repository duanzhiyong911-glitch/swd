package com.swd.ljdw.user.entity.pojo.customapp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 定制应用配置表
 * @TableName t_custom_app
 */
@TableName(value ="t_custom_app")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomApp implements Serializable {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 客户ID
     */
    @TableField(value = "ent_id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    /**
     * 应用名称
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * 定制范围 1:PC 2:APP 3:PC&APP
     */
    @TableField(value = "custom_scope")
    private Integer customScope;

    /**
     * 域名
     */
    @TableField(value = "domain_name")
    private String domainName;

    /**
     * 状态 0:待发布 1:已发布
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * PC导航栏logo路径
     */
    @TableField(value = "pc_nav_logo_path")
    private String pcNavLogoPath;

    /**
     * PC登录框logo路径
     */
    @TableField(value = "pc_login_logo_path")
    private String pcLoginLogoPath;

    /**
     * PC背景图路径
     */
    @TableField(value = "pc_background_image_path")
    private String pcBackgroundImagePath;

    /**
     * PC侧边栏展开logo路径
     */
    @TableField(value = "pc_sidebar_expand_logo_path")
    private String pcSidebarExpandLogoPath;

    /**
     * PC侧边栏收起logo路径
     */
    @TableField(value = "pc_sidebar_collapse_logo_path")
    private String pcSidebarCollapseLogoPath;

    /**
     * PC手机导航logo路径
     */
    @TableField(value = "pc_mobile_nav_logo_path")
    private String pcMobileNavLogoPath;

    /**
     * PC页签图标路径
     */
    @TableField(value = "pc_tab_icon_path")
    private String pcTabIconPath;

    /**
     * 是否显示"我要体验" 0-否,1-是
     */
    @TableField(value = "pc_show_experience")
    private Integer pcShowExperience;

    /**
     * 默认语言
     */
    @TableField(value = "pc_default_language")
    private String pcDefaultLanguage;

    /**
     * APP启动页logo 2倍图
     */
    @TableField(value = "app_launch_logo_2x_path")
    private String appLaunchLogo2xPath;

    /**
     * APP启动页logo 3倍图
     */
    @TableField(value = "app_launch_logo_3x_path")
    private String appLaunchLogo3xPath;

    /**
     * APP登录页logo 2倍图
     */
    @TableField(value = "app_login_logo_2x_path")
    private String appLoginLogo2xPath;

    /**
     * APP登录页logo 3倍图
     */
    @TableField(value = "app_login_logo_3x_path")
    private String appLoginLogo3xPath;

    /**
     * APP启动页底部logo 2倍图
     */
    @TableField(value = "app_launch_bottom_logo_2x_path")
    private String appLaunchBottomLogo2xPath;

    /**
     * APP启动页底部logo 3倍图
     */
    @TableField(value = "app_launch_bottom_logo_3x_path")
    private String appLaunchBottomLogo3xPath;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}