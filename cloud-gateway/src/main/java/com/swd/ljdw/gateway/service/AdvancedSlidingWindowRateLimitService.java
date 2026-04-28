package com.swd.ljdw.gateway.service;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.gateway.config.AdvancedSlidingWindowRateLimitProperties;
import com.swd.ljdw.gateway.entity.LimitResult;
import com.swd.ljdw.gateway.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author LSY
 * @since 2025/9/28
 */
@Slf4j
@Component
public class AdvancedSlidingWindowRateLimitService implements RateLimitService {
    @Autowired
    private RedisUtils redisUtils;

    private static final String BASE_DIR = "redisScript/advancedSlidingWindowRateLimit";
    private static final String CHECK_AND_REDUCE_BAN_LEVEL_SCRIPT_PATH = BASE_DIR + "/checkAndReduceBanLevel.lua";
    private static final String RECORD_AND_UPDATE_SCRIPT_PATH = BASE_DIR + "/recordAndUpdate.lua";
    private static final RedisScript<String> CHECK_AND_REDUCE_BAN_LEVEL_SCRIPT = RedisScript.of(new ClassPathResource(CHECK_AND_REDUCE_BAN_LEVEL_SCRIPT_PATH), String.class);
    private static final RedisScript<String> RECORD_AND_UPDATE_SCRIPT = RedisScript.of(new ClassPathResource(RECORD_AND_UPDATE_SCRIPT_PATH), String.class);

    @Override
    public LimitResult getLimitResult(String key, long currentTime) {
        String banUntilStr = redisUtils.get(RedisConstant.getRateLimitAdvancedSlidingWindowBanUntilKey(key));
        if (StringUtils.isBlank(banUntilStr)) {
            return LimitResult.allowed();
        }
        long banUntil = Long.parseLong(banUntilStr);
        long remain = banUntil - currentTime;
        return remain > 0 ? LimitResult.banned(remain) : LimitResult.allowed();
    }

    @Override
    public void checkAndReduceBanLevel(String key, long currentTime, AdvancedSlidingWindowRateLimitProperties properties) {
        String result = redisUtils.execute(CHECK_AND_REDUCE_BAN_LEVEL_SCRIPT,
                                            Arrays.asList(RedisConstant.getRateLimitAdvancedSlidingWindowBanLevelKey(key), RedisConstant.getRateLimitAdvancedSlidingWindowLastViolationKey(key)),
                                            properties.getObservationPeriodJsonStr(),
                                            Objects.toString(properties.getMaxObservationPeriod()),
                                            Objects.toString(currentTime));
        log.info("checkAndReduceBanLevel for [key:{} currentTime:{}]  execute succeed [{}]", key, currentTime, result);
    }

    @Override
    public void recordAndUpdate(String key, long currentTime, String identifier, AdvancedSlidingWindowRateLimitProperties properties) {
        String result = redisUtils.execute(RECORD_AND_UPDATE_SCRIPT,
                                            Arrays.asList(RedisConstant.getRateLimitAdvancedSlidingWindowRecordKey(key), RedisConstant.getRateLimitAdvancedSlidingWindowLastViolationKey(key),
                                                    RedisConstant.getRateLimitAdvancedSlidingWindowBanUntilKey(key), RedisConstant.getRateLimitAdvancedSlidingWindowBanLevelKey(key)),
                                            Objects.toString(currentTime),
                                            identifier,
                                            Objects.toString(properties.getWindowMs()),
                                            Objects.toString(properties.getBaseLimit()),
                                            Objects.toString(properties.getMaxBanLevel()),
                                            Objects.toString(properties.getBanDurationJsonStr()));
        log.info("recordAndUpdate for [key:{} currentTime:{} identifier:{}] execute succeed [{}]", key, currentTime, identifier, result);
    }
}
