package com.swd.ljdw.gateway.service;

import com.swd.ljdw.gateway.config.AdvancedSlidingWindowRateLimitProperties;
import com.swd.ljdw.gateway.entity.LimitResult;

/**
 * @author LSY
 * @since 2025/9/28
 */
public interface RateLimitService {

    LimitResult getLimitResult(String key, long currentTime);

    void checkAndReduceBanLevel(String key, long currentTime, AdvancedSlidingWindowRateLimitProperties properties);

    void recordAndUpdate(String key, long currentTime, String identifier, AdvancedSlidingWindowRateLimitProperties properties);
}
