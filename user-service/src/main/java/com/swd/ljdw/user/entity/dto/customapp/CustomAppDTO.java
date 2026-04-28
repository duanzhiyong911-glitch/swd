package com.swd.ljdw.user.entity.dto.customapp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author 20438
 */
@Data
@ApiModel("定制应用配置保存DTO")
public class CustomAppDTO {

    @ApiModelProperty(value = "应用ID")
    private Long id;

    @ApiModelProperty(value = "客户ID")
    private Long entId;

    @ApiModelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty(value = "定制范围 1:PC 2:APP 3:PC&APP")
    private Integer customScope;

    @ApiModelProperty(value = "域名")
    private String domainName;

    @ApiModelProperty(value = "状态 0:待发布 1:已发布")
    private Integer status;

    // PC 相关
    @ApiModelProperty(value = "PC导航栏logo路径")
    private String pcNavLogoPath;

    @ApiModelProperty(value = "PC登录框logo路径")
    private String pcLoginLogoPath;

    @ApiModelProperty(value = "PC背景图路径")
    private String pcBackgroundImagePath;

    @ApiModelProperty(value = "PC侧边栏展开logo路径")
    private String pcSidebarExpandLogoPath;

    @ApiModelProperty(value = "PC侧边栏收起logo路径")
    private String pcSidebarCollapseLogoPath;

    @ApiModelProperty(value = "PC手机导航logo路径")
    private String pcMobileNavLogoPath;

    @ApiModelProperty(value = "PC页签图标路径")
    private String pcTabIconPath;

    @ApiModelProperty(value = "是否显示\"我要体验\" 0-否,1-是")
    private Integer pcShowExperience;

    @ApiModelProperty(value = "PC默认语言")
    private String pcDefaultLanguage;

    // APP 相关
    @ApiModelProperty(value = "APP启动页logo 2倍图")
    private String appLaunchLogo2xPath;

    @ApiModelProperty(value = "APP启动页logo 3倍图")
    private String appLaunchLogo3xPath;

    @ApiModelProperty(value = "APP登录页logo 2倍图")
    private String appLoginLogo2xPath;

    @ApiModelProperty(value = "APP登录页logo 3倍图")
    private String appLoginLogo3xPath;

    @ApiModelProperty(value = "APP启动页底部logo 2倍图")
    private String appLaunchBottomLogo2xPath;

    @ApiModelProperty(value = "APP启动页底部logo 3倍图")
    private String appLaunchBottomLogo3xPath;

    // SSL 相关
    @ApiModelProperty(value = "Ssl列表")
    private List<CustomAppSslDTO> customAppSslList;
}


