package com.swd.ljdw.device.config;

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
     * 监控线程池
     */
    @Bean(name = "monitorThreadPool")
    public ThreadPoolTaskExecutor monitorThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "monitor-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 发货线程池
     */
    @Bean(name = "orderShipThreadPool")
    public ThreadPoolTaskExecutor orderShipThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "orderShip-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 套餐赋予线程池
     */
    @Bean(name = "packageGiveThreadPool")
    public ThreadPoolTaskExecutor packageGiveThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "packageGive-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 自定义导出线程池
     */
    @Bean(name = "exportCustomThreadPool")
    public ThreadPoolTaskExecutor exportCustomThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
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
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    @Bean
    public ThreadPoolTaskExecutor delayOfflineAsyncExecutor(@Value("${delay-offline-async-executor.core-pool-size:30}") int corePoolSize,
                                                            @Value("${delay-offline-async-executor.maximum-pool-size:50}") int maximumPoolSize,
                                                            @Value("${delay-offline-async-executor.keep-alive-time:60}") int keepAliveTime,
                                                            @Value("${delay-offline-async-executor.work-queue-capacity:10000}") int workQueueCapacity,
                                                            @Value("${delay-offline-async-executor.thread-name-prefix:delayOfflineAsyncExecutor}") String threadNamePrefix) {
        return CustomThreadPoolBuilder.buildThreadPool(
                corePoolSize, maximumPoolSize,
                workQueueCapacity,
                threadNamePrefix,
                keepAliveTime,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    @Bean
    public ThreadPoolTaskExecutor delayFallbackVersionMsgExecutor(@Value("#{${delay-fallback-version-msg-executor.core-pool-size-spel}}") int corePoolSize,
                                                                  @Value("#{${delay-fallback-version-msg-executor.maximum-pool-size-spel}}") int maximumPoolSize,
                                                                  @Value("${delay-fallback-version-msg-executor.keep-alive-time}") int keepAliveTime,
                                                                  @Value("${delay-fallback-version-msg-executor.work-queue-capacity}") int workQueueCapacity,
                                                                  @Value("${delay-fallback-version-msg-executor.thread-name-prefix}") String threadNamePrefix) {
        return CustomThreadPoolBuilder.buildThreadPool(
                corePoolSize, maximumPoolSize,
                workQueueCapacity,
                threadNamePrefix,
                keepAliveTime,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }


    /**
     * 排行线程池
     */
    @Bean
    public ThreadPoolTaskExecutor rankAsyncExecutor() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "rank-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }


    /**
     * 监控线程池
     */
    @Bean(name = "rollCallThreadPool")
    public ThreadPoolTaskExecutor rollCallThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "rollCall-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 并发删除设备
     */
    @Bean(name = "delCarBatchThreadPool")
    public ThreadPoolTaskExecutor delCarBatchThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "delCarBatch-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * delayAlarmExecutor 线程池配置，适用于延迟告警处理场景
     * IO密集
     */
    @Bean(name = "delayAlarmExecutor")
    public ThreadPoolTaskExecutor delayAlarmExecutor() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS * 2,
                AVAIL_PROCESSORS * 6,
                2000,
                "delayAlarmExecutor-",
                60,
                r -> {
                    Thread thread = new Thread(r, "delayAlarmExecutor-" + threadNumber.getAndIncrement());
                    thread.setUncaughtExceptionHandler((t, e) -> {
                        log.error("线程[{}]抛出了异常", t.getName(), e);
                    });
                    return thread;
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * delayQueueAlarmExecutor 线程池配置，适用于延迟告警处理场景
     * IO密集
     */
    @Bean(name = "delayQueueAlarmExecutor")
    public ThreadPoolTaskExecutor delayQueueAlarmExecutor() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS * 2,
                AVAIL_PROCESSORS * 6,
                2000,
                "delayQueueAlarmExecutor-",
                60,
                r -> {
                    Thread thread = new Thread(r, "delayQueueAlarmExecutor-" + threadNumber.getAndIncrement());
                    thread.setUncaughtExceptionHandler((t, e) -> {
                        log.error("线程[{}]抛出了异常", t.getName(), e);
                    });
                    return thread;
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 状态获取
     */
    @Bean(name = "carStatusThreadPool")
    public ThreadPoolTaskExecutor carStatusThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "monitor-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 并发批量入库最后一次点位
     */
    @Bean(name = "insertLastPosBatchThreadPool")
    public ThreadPoolTaskExecutor insertLastPosBatchThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                5000,
                "insertLastPosBatch-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 首页-客户统计线程池
     */
    @Bean(name = "customerStatisticsThreadPool")
    public ThreadPoolTaskExecutor customerStatisticsThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                1000,
                "customerStatistics-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    @Bean(name = "remoteControlThreadPool")
    public ThreadPoolTaskExecutor remoteControlThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "remoteControl-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    @Bean(name = "salesStatisticalThreadPool")
    public ThreadPoolTaskExecutor deviceSalesStatisticalThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "deviceSalesStatistical-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
