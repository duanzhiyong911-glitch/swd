package com.swd.ljdw.general.config;

import com.swd.ljdw.base.core.threadPool.CustomThreadPoolBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author LSY
 * @since 2023/3/23
 */
@Slf4j
@EnableAsync
@Configuration
public class AsyncConfig {
    private final static int AVAIL_PROCESSORS = Runtime.getRuntime().availableProcessors();
    private final AtomicInteger threadNumber = new AtomicInteger(1);

    /**
     * 自定义导出线程池
     */
    @Bean(name = "exportCustomThreadPool")
    public ThreadPoolTaskExecutor exportCustomThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                5000,
                "exportCustom-",
                60,
                r -> {
                    Thread thread = new Thread(r, "exportCustom-" + threadNumber.getAndIncrement());
                    thread.setUncaughtExceptionHandler((t, e) -> {
                        // 记录子线程异常
                        log.error("线程[{}]抛出了异常", t.getName(), e);
                    });
                    return thread;
                },
                new ThreadPoolExecutor.AbortPolicy()
        );
    }

    @Bean
    public ThreadPoolTaskExecutor longSpanTimingMessageExecutor(@Value("#{${long-span-timing-message-executor.core-pool-size-spel}}") int corePoolSize,
                                                                @Value("#{${long-span-timing-message-executor.maximum-pool-size-spel}}") int maximumPoolSize,
                                                                @Value("${long-span-timing-message-executor.keep-alive-time}") int keepAliveTime,
                                                                @Value("${long-span-timing-message-executor.work-queue-capacity}") int workQueueCapacity,
                                                                @Value("${long-span-timing-message-executor.thread-name-prefix}") String threadNamePrefix) {
        return CustomThreadPoolBuilder.buildThreadPool(
                corePoolSize, maximumPoolSize,
                workQueueCapacity,
                threadNamePrefix,
                keepAliveTime,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
