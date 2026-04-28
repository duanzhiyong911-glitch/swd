package com.swd.ljdw.gateway.filter;

import com.swd.ljdw.base.core.util.IPUtil;
import com.swd.ljdw.gateway.config.AdvancedSlidingWindowRateLimitProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * @author LSY
 * @since 2025/9/30
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "rate-limit.advanced-sliding-window.ip", name = "enabled", havingValue = "true")
public class LoginSafetyByIpFilter extends LoginSafetyFilter implements Ordered {
    @Autowired
    @Qualifier("ipAdvancedSlidingWindowRateLimitProperties")
    private AdvancedSlidingWindowRateLimitProperties properties;

    @Override
    protected Mono<String> getKey(ServerWebExchange exchange) {
        String realIp = IPUtil.getRemoteIp(exchange.getRequest());
        if (StringUtils.isBlank(realIp)) {
            // 无法获取IP，跳过
            log.warn("无法获取IP");
            return Mono.empty();
        }
        return Mono.just(realIp);
    }

    @Override
    protected AdvancedSlidingWindowRateLimitProperties getProperties() {
        return properties;
    }

    @Override
    public int getOrder() {
        return -50;
    }
}
