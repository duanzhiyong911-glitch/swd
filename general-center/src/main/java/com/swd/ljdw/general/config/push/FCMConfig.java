package com.swd.ljdw.general.config.push;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "push.fcm")
public class FCMConfig {

    /**
     * 路径
     */
    private Map<String, String> credentialsPath;

    /**
     * 代理ip
     */
    private String proxyHost;

    /**
     * 代理端口
     */
    private String proxyPort;
}
