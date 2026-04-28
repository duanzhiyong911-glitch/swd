package com.swd.ljdw.gateway.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * @author LSY
 * @since 2025/9/28
 */
@Configuration
public class AdvancedSlidingWindowRateLimitConfig {
    @Bean
    @Validated
    @ConfigurationProperties(prefix = "rate-limit.advanced-sliding-window.ip")
    @ConditionalOnProperty(prefix = "rate-limit.advanced-sliding-window.ip", name = "enabled")
    public AdvancedSlidingWindowRateLimitProperties ipAdvancedSlidingWindowRateLimitProperties() {
        return new AdvancedSlidingWindowRateLimitProperties();
    }

    @Bean
    @Validated
    @ConfigurationProperties(prefix = "rate-limit.advanced-sliding-window.ip-username")
    @ConditionalOnProperty(prefix = "rate-limit.advanced-sliding-window.ip-username", name = "enabled")
    public AdvancedSlidingWindowRateLimitProperties ipUserNameAdvancedSlidingWindowRateLimitProperties() {
        return new AdvancedSlidingWindowRateLimitProperties();
    }
}
