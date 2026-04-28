package com.swd.ljdw.multimedia.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author LSY
 * @since 2023/6/29
 */
@Configuration
public class AliFunctionConfiguration {

    @Bean
    @ConfigurationProperties(prefix = "ali.function.zip-oss")
    public FunctionConfig zipOssFunctionConfig() {
        return new FunctionConfig();
    }
}
