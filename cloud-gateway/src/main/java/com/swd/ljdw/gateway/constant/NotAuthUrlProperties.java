package com.swd.ljdw.gateway.constant;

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
    
    private LinkedHashSet<String> forbiddenDemoUserUrls;
    
    private LinkedHashSet<String> openApiUri;
    
    private LinkedHashSet<String> openUpdateUri;
    
    private List<String> contactInformation;
    
    private List<String> clientType;

    private LinkedHashSet<String> openApiShouldSkipUrls;

    private Long demoUserId;

    private Boolean tokenLengthFlag;
}
