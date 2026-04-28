package com.swd.ljdw.alarm.config;

import com.swd.ljdw.base.core.threadPool.CustomThreadPoolBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author LSY
 * @since 2023/3/23
 */
@EnableAsync
@Configuration
public class AsyncConfig {
    private static final int AVAIL_PROCESSORS = Runtime.getRuntime().availableProcessors();

    @Bean
    public ThreadPoolTaskExecutor alarmAsyncExecutor(@Value("#{${alarm-async-executor.core-pool-size-spel}}") int corePoolSize,
                                                     @Value("#{${alarm-async-executor.maximum-pool-size-spel}}") int maximumPoolSize,
                                                     @Value("${alarm-async-executor.keep-alive-time}") int keepAliveTime,
                                                     @Value("${alarm-async-executor.work-queue-capacity}") int workQueueCapacity,
                                                     @Value("${alarm-async-executor.thread-name-prefix}") String threadNamePrefix) {
        return CustomThreadPoolBuilder.buildThreadPool(
                corePoolSize, maximumPoolSize,
                workQueueCapacity,
                threadNamePrefix,
                keepAliveTime,
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    @Bean
    public ThreadPoolTaskExecutor openSourceAsyncExecutor(@Value("${open-source-async-executor.core-pool-size}") int corePoolSize,
                                                          @Value("${open-source-async-executor.maximum-pool-size}") int maximumPoolSize,
                                                          @Value("${open-source-async-executor.keep-alive-time}") int keepAliveTime,
                                                          @Value("${open-source-async-executor.work-queue-capacity}") int workQueueCapacity,
                                                          @Value("${open-source-async-executor.thread-name-prefix}") String threadNamePrefix) {
        return CustomThreadPoolBuilder.buildThreadPool(
                corePoolSize, maximumPoolSize,
                workQueueCapacity,
                threadNamePrefix,
                keepAliveTime,
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    @Bean(name = "editBatchThreadPool")
    public ThreadPoolTaskExecutor editBatchThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "editBatch-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }


    /**
     * 定位日志数据清洗线程池
     */
    @Bean(name = "posLogThreadPool")
    public ThreadPoolTaskExecutor posLogThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "posLogInsert-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
