package com.swd.ljdw.location.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "wayz.loc-api")
public class WayzApiConfig {
    /**
     * 应用key
     */
    private String accessKey;
    /**
     * 请求url
     */
    private String url;

    /**
     * 返回坐标系格式默认 gcj02,三种格式（gcj02,wgs84,bd0
     */
    private String responseSprf;

}
