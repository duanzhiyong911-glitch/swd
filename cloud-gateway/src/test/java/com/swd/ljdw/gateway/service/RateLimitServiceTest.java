package com.swd.ljdw.gateway.service;

import com.swd.ljdw.gateway.ApiGatewayApplication;
import com.swd.ljdw.gateway.config.AdvancedSlidingWindowRateLimitProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

/**
 * @author LSY
 * @since 2025/9/29
 */
@SpringBootTest(classes = ApiGatewayApplication.class)
class RateLimitServiceTest {
    @Autowired
    private RateLimitService rateLimitService;
    @Autowired
    @Qualifier("ipUserNameAdvancedSlidingWindowRateLimitProperties")
    private AdvancedSlidingWindowRateLimitProperties properties;

    private static final String KEY = "127.0.0.1:RateLimitServiceTest";

    @Test
    void getLimitResult() {
        rateLimitService.getLimitResult(KEY, System.currentTimeMillis());
    }

    @Test
    void checkAndReduceBanLevel() {
        rateLimitService.checkAndReduceBanLevel(KEY, System.currentTimeMillis(), properties);
    }

    @Test
    void recordAndUpdate() {
        rateLimitService.recordAndUpdate(KEY, System.currentTimeMillis(), UUID.randomUUID().toString(), properties);
    }
}