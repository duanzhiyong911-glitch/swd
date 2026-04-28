package com.swd.ljdw.alarm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/2/3
 */
@Data
@Component
@ConfigurationProperties(prefix = "chevip")
public class CheVipProperties {
    private String url;
    private Long entId;
}
