package com.swd.ljdw.gateway.filter;

import com.swd.ljdw.base.core.util.IPUtil;
import com.swd.ljdw.gateway.config.AdvancedSlidingWindowRateLimitProperties;
import com.swd.ljdw.gateway.util.ParamUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.event.EnableBodyCachingEvent;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;

/**
 * @author LSY
 * @since 2025/9/30
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "rate-limit.advanced-sliding-window.ip-username", name = "enabled", havingValue = "true")
public class LoginSafetyByIpUsernameFilter extends LoginSafetyFilter implements ApplicationEventPublisherAware, Ordered {
    @Autowired
    @Qualifier("ipUserNameAdvancedSlidingWindowRateLimitProperties")
    private AdvancedSlidingWindowRateLimitProperties properties;

    @Autowired
    private RouteLocator routeLocator;

    private ApplicationEventPublisher publisher;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostConstruct
    public void init(){
        routeLocator.getRoutes().subscribe(route -> {
            EnableBodyCachingEvent enableBodyCachingEvent = new EnableBodyCachingEvent(this, route.getId());
            publisher.publishEvent(enableBodyCachingEvent);
        });
    }

    @Override
    protected Mono<String> getKey(ServerWebExchange exchange) {
        String realIp = IPUtil.getRemoteIp(exchange.getRequest());
        if (StringUtils.isBlank(realIp)) {
            // 无法获取IP，跳过
            log.warn("无法获取IP");
            return Mono.empty();
        }

        // 获取用户名
        return ParamUtils.getParam(exchange.getRequest(), "name")
                .switchIfEmpty(Mono.fromRunnable(() -> log.warn("无法获取用户名")).then(Mono.empty()))
                .map(name -> realIp + ":" + name);
    }

    @Override
    protected AdvancedSlidingWindowRateLimitProperties getProperties() {
        return properties;
    }

    @Override
    public int getOrder() {
        return -40;
    }
}
