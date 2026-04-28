package com.swd.ljdw.user.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xJh
 * @date 2025/10/16
 **/
@Configuration
@ConfigurationProperties(prefix = "web.url")
@Data
public class TrackShareConfig {
    /**
     * 实际位置分享默认链接
     * http://192.168.100.87:9080/gpstrack/test/index
     */
    private String domainName;

    /**
     * 实际位置分享默认后缀
     * /#/track?maptype=%s&lang=%s&shareId=%s&carId=%s
     */
    private String trackSuffix;

    /**
     * 历史轨迹分享默认后缀
     * /#/trackShare?maptype=%s&lang=%s&carId=%s&machineName=%s&pointType=%s&interval=%s&timeFormat=%s
     */
    private String trackShareSuffix;

    /**
     * 定制应用默认包
     * com.gps.gljustrack,com.justrack.www
     */
    private List<String> customAppDefault;

    /**
     * App ID 到域名的映射
     */
    private Map<String, String> appIdDomainMap = new HashMap<>();
}
