package com.swd.ljdw.gateway.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.gateway.config.AdvancedSlidingWindowRateLimitProperties;
import com.swd.ljdw.gateway.entity.LimitResult;
import com.swd.ljdw.gateway.service.RateLimitService;
import io.netty.buffer.EmptyByteBuf;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.reactivestreams.Publisher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.NettyDataBuffer;
import org.springframework.core.io.buffer.NettyDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author LSY
 * @since 2025/9/28
 */
@Slf4j
public abstract class LoginSafetyFilter implements GlobalFilter {
    @Resource
    private RateLimitService rateLimitService;
    @Resource
    @Qualifier("loginSafetyFilterAsyncExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    public static final String IGNORED_TRACE = "Ignored_Trace";

    private static final List<String> LOGIN_FAIL_CODE_LIST = Arrays.asList("-10003", "C08008");
    private static final List<String> LOGIN_SUCCESS_CODE_LIST = Arrays.asList("200");

    private static final String BLOCKED_RESPONSE = "{\"ret\": 0, \"code\": \"C08001\", \"msg\": \"频繁登录失败，请稍后再试！\", \"dialog\": true, \"transCode\": \"100686\"}";

    protected abstract Mono<String> getKey(ServerWebExchange exchange);

    protected abstract AdvancedSlidingWindowRateLimitProperties getProperties();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        AdvancedSlidingWindowRateLimitProperties properties = getProperties();
        if (!properties.getEnabled()) {
            return chain.filter(exchange);
        }
        String path = exchange.getRequest().getURI().getPath();
        List<String> protectedUrls = properties.getProtectedUrls();
        if (CollectionUtils.isEmpty(protectedUrls)
                || !protectedUrls.contains(path)) {
            return chain.filter(exchange);
        }
        return getKey(exchange)
                .defaultIfEmpty(StringUtils.EMPTY)
                .flatMap(key -> {
                    if (StringUtils.isBlank(key)) {
                        return chain.filter(exchange);
                    }

                    long currentTime = System.currentTimeMillis();

                    LimitResult limitResult = rateLimitService.getLimitResult(key, currentTime);
                    if (limitResult.isLimited()) {
                        log.warn("Login request blocked: {} , remain: {} ms", key, limitResult.getRemain());
                        ServerHttpResponse response = exchange.getResponse();
                        response.setStatusCode(HttpStatus.OK);
                        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
                        return response.writeWith(Flux.just(response.bufferFactory().wrap(BLOCKED_RESPONSE.getBytes(StandardCharsets.UTF_8))));
                    }

                    // 添加后置处理，不阻塞响应返回
                    ServerHttpResponse originalResponse = exchange.getResponse();
                    AtomicReference<DataBuffer> reference = new AtomicReference<>();
                    ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(originalResponse) {
                        @Override
                        public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
                            ServerHttpResponse response = exchange.getResponse();
                            NettyDataBufferFactory factory = (NettyDataBufferFactory) response.bufferFactory();
                            Mono<Void> responseMono = DataBufferUtils.join(body)
                                    .defaultIfEmpty(factory.wrap(new EmptyByteBuf(factory.getByteBufAllocator())))
                                    .flatMap(dataBuffer -> {
                                        reference.set(dataBuffer);
                                        NettyDataBuffer pdb = (NettyDataBuffer) dataBuffer;
                                        NettyDataBuffer wrap = pdb.factory().wrap(pdb.getNativeBuffer().retainedSlice());
                                        return super.writeWith(Flux.just(wrap));
                                    });
                            // 在响应返回后再进行处理，不阻塞响应返回
                            return responseMono.doOnSuccess(aVoid -> {
                                // 异步处理响应结果，不影响客户端接收响应
                                handleResponsePostProcessing(key, currentTime, reference.get())
                                        .subscribeOn(Schedulers.fromExecutorService(threadPoolTaskExecutor.getThreadPoolExecutor(), "LoginSafetyFilter"))
                                        .subscribe();
                            });
                        }
                    };

                    return chain.filter(exchange.mutate().response(decoratedResponse).build());
                });
    }

    /**
     * 处理响应后的逻辑，不阻塞主响应流程
     *
     * @param key                限流键
     * @param currentTime        当前时间
     * @param responseDataBuffer 响应内容
     *
     * @return Mono<Void>
     */
    private Mono<Void> handleResponsePostProcessing(String key, long currentTime, DataBuffer responseDataBuffer) {
        try {
            return Mono.fromRunnable(() -> {
                log.debug("Handling post-processing for key: {}", key);
                Boolean succeed = isLoginSucceed(responseDataBuffer);
                if (Objects.isNull(succeed)) {
                    return;
                }
                if (succeed) {
                    rateLimitService.checkAndReduceBanLevel(key, currentTime, getProperties());
                } else {
                    // 兼容没有接入skywalking的情况
                    String identifier = TraceContext.traceId();
                    identifier = StringUtils.isBlank(identifier) || Objects.equals(identifier, IGNORED_TRACE) ? Objects.toString(currentTime) : identifier;
                    rateLimitService.recordAndUpdate(key, currentTime, identifier, getProperties());
                }
                log.debug("Performing async post-processing for request with key: {}", key);
            }).then();
        } catch (Exception e) {
            log.error("Error in handleResponsePostProcessing for key: {}", key, e);
            return Mono.empty();
        }
    }

    /**
     * 判断响应内容是否成功
     *
     * @param responseDataBuffer 响应内容
     *
     * @return Boolean true 登录成功 / false 登录失败 / null 其他
     */
    private Boolean isLoginSucceed(DataBuffer responseDataBuffer) {
        try {
            String response = responseDataBuffer.toString(StandardCharsets.UTF_8);
            log.debug("response body : {}", response);
            JSONObject jsonObject = JSON.parseObject(response);
            String code = jsonObject.getString("code");
            if (LOGIN_SUCCESS_CODE_LIST.contains(code)) {
                return true;
            } else if (LOGIN_FAIL_CODE_LIST.contains(code)) {
                return false;
            }
            return null;
        } finally {
            DataBufferUtils.release(responseDataBuffer);
        }
    }

}