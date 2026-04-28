package com.swd.ljdw.protocol.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 康凯斯配置
 * @author LSY
 * @since 2021/10/25
 */
@Data
@Component
@ConfigurationProperties(prefix = "concox")
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class ConcoxConfig {
    /** 服务ip */
    private String ip;
    /** 服务端口 */
    private Integer port;
}
