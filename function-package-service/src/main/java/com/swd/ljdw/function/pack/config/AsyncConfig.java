package com.swd.ljdw.function.pack.config;

import com.swd.ljdw.base.core.threadPool.CustomThreadPoolBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author zcone
 */
@EnableAsync
@Configuration
public class AsyncConfig {

    private final static int AVAIL_PROCESSORS = Runtime.getRuntime().availableProcessors();

    @Bean
    public ThreadPoolTaskExecutor commonAsyncExecutor() {
        return CustomThreadPoolBuilder.buildThreadPool(AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                10000,
                "commonAsyncExecutor",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * 发货线程池
     */
    @Bean(name = "orderShipThreadPool")
    public ThreadPoolTaskExecutor orderShipThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "orderShipThreadPool",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * saas-发货线程池
     */
    @Bean(name = "saasOrderShipThreadPool")
    public ThreadPoolTaskExecutor saasOrderShipThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "saasOrderShipThreadPool",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }


    @Bean(name = "functionPackageThreadPool")
    public ThreadPoolTaskExecutor functionPackageThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                10, 20, 50, "functionPackageThreadPool",
                new ThreadPoolExecutor.AbortPolicy()
        );
    }

}
