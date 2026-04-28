package com.swd.ljdw.user.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * <p>
 * 微信配置
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "external.wechat")
public class WeChatConfig {
    /**
     * 应用唯一标识，在微信开放平台提交应用审核通过后获得
     */
    public String appid = "APP版微信appid";
    /**
     * 应用密钥AppSecret，在微信开放平台提交应用审核通过后获得
     */
    public String secret = "APP版微信secret";
    /**
     * 获取token url
     */
    public String getTokenOpenidUrl = "https://api.weixin.qq.com/sns/oauth2/access_token";
    /**
     * 获取用户信息url
     */
    public String getWeChatUserinfoUrl = "https://api.weixin.qq.com/sns/userinfo";
}
