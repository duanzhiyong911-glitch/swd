package com.swd.ljdw.protocol.config;

import com.swd.ljdw.protocol.support.YamlPropertySourceFactory;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author LSY
 * @since 2022/2/17
 */
@Data
@Validated
@Component
@ConfigurationProperties(prefix = ProtocolProperties.PROPERTY_SOURCE_PREFIX)
@PropertySource(value = ProtocolProperties.PROPERTY_SOURCE_PATH, factory = YamlPropertySourceFactory.class)
public class ProtocolProperties {
    /** 配置前缀 */
    public static final String PROPERTY_SOURCE_PREFIX = "netty";
    /** 配置路径 */
    public static final String PROPERTY_SOURCE_PATH = "classpath:protocol-config.yml";

    /** 协议配置 */
    @NotEmpty
    private List<ProtocolProperty> protocols;
}
