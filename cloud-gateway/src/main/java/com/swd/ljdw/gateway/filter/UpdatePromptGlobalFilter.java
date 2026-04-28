package com.swd.ljdw.gateway.filter;


import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.gateway.constant.NotAuthUrlProperties;
import com.swd.ljdw.gateway.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;


/**
 * @Description 对外API的全局过滤器
 * @Author wangyi
 * @Date 2025-01-14
 */
@Component
@RefreshScope
@Slf4j
public class UpdatePromptGlobalFilter implements GlobalFilter, Ordered {
    
    @Value("${update.startTime}")
    private String startTime;
    
    @Value("${update.endTime}")
    private String endTime;
    
    @Value("${update.isOpen}")
    private Boolean isOpen;
    
    @Value("${update.updatePrompt}")
    private String updatePrompt;
    
    @Resource
    private NotAuthUrlProperties notAuthUrlProperties;
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (isOpen == null || !isOpen) {
            // 版本更新未开启，直接放行
            return chain.filter(exchange);
        }
        String path = exchange.getRequest().getURI().getPath();
        if (notAuthUrlProperties.getOpenUpdateUri().contains(path)) {
            return chain.filter(exchange);
        }
        
        try {
            String nowTime = DateTimeUtil.getNowTime();
            if (!DateTimeUtil.compare_date(nowTime, startTime) && DateTimeUtil.compare_date(nowTime, endTime)) {
                log.debug("版本维护时间, 拦截接口");
                ServerHttpResponse originalResponse = exchange.getResponse();
                String lang = exchange.getRequest().getHeaders().getFirst("Accept-Language");
                String responseBody = ExceptionUtils.getApiExceptionString(originalResponse, lang, updatePrompt);
                return originalResponse.writeWith(Mono.just(originalResponse.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8))));
            }
        } catch (Exception e) {
            log.error("校验时间错误", e);
        }
        return chain.filter(exchange);
    }
    
    @Override
    public int getOrder() {
        return -20;
    }
    
}
