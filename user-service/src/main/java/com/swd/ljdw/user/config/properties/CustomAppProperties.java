package com.swd.ljdw.user.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;


/**
 * @author 20438
 */
@Configuration
@ConfigurationProperties(prefix = "custom.app")
@Data
public class CustomAppProperties {

    /**
     * PC导航栏logo路径
     */
    private String pcNavLogoPath;

    /**
     * PC登录框logo路径
     */
    private String pcLoginLogoPath;

    /**
     * PC背景图路径
     */
    private String pcBackgroundImagePath;

    /**
     * PC侧边栏展开logo路径
     */
    private String pcSidebarExpandLogoPath;

    /**
     * PC侧边栏收起logo路径
     */
    private String pcSidebarCollapseLogoPath;

    /**
     * PC手机导航logo路径
     */
    private String pcMobileNavLogoPath;

    /**
     * PC页签图标路径
     */
    private String pcTabIconPath;

    /**
     * APP启动页logo 2倍图
     */
    private String appLaunchLogo2xPath;

    /**
     * APP启动页logo 3倍图
     */
    private String appLaunchLogo3xPath;

    /**
     * APP登录页logo 2倍图
     */
    private String appLoginLogo2xPath;

    /**
     * APP登录页logo 3倍图
     */
    private String appLoginLogo3xPath;

    /**
     * APP启动页底部logo 2倍图
     */
    private String appLaunchBottomLogo2xPath;

    /**
     * APP启动页底部logo 3倍图
     */
    private String appLaunchBottomLogo3xPath;
}
