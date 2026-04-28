package com.swd.ljdw.general.constant;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * 全局过滤器 排除指定路径
 * @author ivanhuang
 */
@Data
@Component
@ConfigurationProperties("gateway")
public class NotAuthUrlProperties {

    private LinkedHashSet<String> shouldSkipUrls;
    
}
