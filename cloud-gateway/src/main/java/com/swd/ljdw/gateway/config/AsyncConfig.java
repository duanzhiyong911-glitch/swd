package com.swd.ljdw.gateway.config;

import com.swd.ljdw.base.core.threadPool.CustomThreadPoolBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author LSY
 * @since 2025/9/30
 */
@EnableAsync
@Configuration
public class AsyncConfig {

    private final static int AVAIL_PROCESSORS = Runtime.getRuntime().availableProcessors();
    @Bean
    public ThreadPoolTaskExecutor loginSafetyFilterAsyncExecutor(@Value("#{${login-safety-async-executor.core-pool-size-spel}}") int corePoolSize,
                                                     @Value("#{${login-safety-async-executor.maximum-pool-size-spel}}") int maximumPoolSize,
                                                     @Value("${login-safety-async-executor.keep-alive-time}") int keepAliveTime,
                                                     @Value("${login-safety-async-executor.work-queue-capacity}") int workQueueCapacity,
                                                     @Value("${login-safety-async-executor.thread-name-prefix}") String threadNamePrefix) {
        return CustomThreadPoolBuilder.buildThreadPool(
                corePoolSize, maximumPoolSize,
                workQueueCapacity,
                threadNamePrefix,
                keepAliveTime,
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    /**
     * openapi线程池
     */
    @Bean(name = "openapiThreadPool")
    public ThreadPoolTaskExecutor openapiThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "openapi-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

}
