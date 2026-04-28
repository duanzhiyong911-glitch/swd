package com.swd.ljdw.location.config;


import com.swd.ljdw.base.core.threadPool.CustomThreadPoolBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 自定义线程池使用 demo
 * @author 李渡昌
 */
@Slf4j
@Configuration
public class AsyncConfig {
    private final static int AVAIL_PROCESSORS = Runtime.getRuntime().availableProcessors();
    private final AtomicInteger threadNumber = new AtomicInteger(1);

    @Bean("locationThreadPool")
    public ThreadPoolTaskExecutor locationThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                10, 20, 50, "locationThreadPool",
                new ThreadPoolExecutor.AbortPolicy()
        );
    }

    @Bean(name = "takeAddressThreadPool")
    public ThreadPoolTaskExecutor takeAddressThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "takeAddress-",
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
     * 车辆状态查询线程池
     */
    @Bean(name = "carStatusThreadPool")
    public ThreadPoolTaskExecutor carStatusThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "carStatus-",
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
     * 定位线程池
     */
    @Bean(name = "positionThreadPool")
    public ThreadPoolTaskExecutor positionThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "position-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
    
    /**
     * 油量解析线程池
     */
    @Bean(name = "oilAnalysisThreadPool")
    public ThreadPoolExecutor oilAnalysisThreadPool(){
        return new ThreadPoolExecutor(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(200),
                new ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "oilAnalysis-"+threadNumber.getAndIncrement());
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
