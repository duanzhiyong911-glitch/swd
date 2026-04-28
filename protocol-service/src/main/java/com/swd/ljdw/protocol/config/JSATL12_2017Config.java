package com.swd.ljdw.protocol.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JSATL12-2017协议配置
 * @author LSY
 * @since 2022/11/9
 */
@Data
@Component
@ConfigurationProperties(prefix = "jsatl12v2017")
public class JSATL12_2017Config {
    /** 服务ip */
    private String ip;
    /** 服务端口 */
    private Integer port;
}
