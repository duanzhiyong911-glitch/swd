package com.swd.ljdw.user.config;

import com.swd.ljdw.base.core.threadPool.CustomThreadPoolBuilder;
import lombok.extern.slf4j.Slf4j;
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
    @Bean(name = "commonUserThreadPool")
    public ThreadPoolTaskExecutor commonUserThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "commonUser-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    /**
     * mau 用户查询线程池
     */
    @Bean(name = "mauUserThreadPool")
    public ThreadPoolTaskExecutor mauUserThreadPool() {
        return CustomThreadPoolBuilder.buildThreadPool(
                AVAIL_PROCESSORS + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                200,
                "mauUser-",
                60,
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

}
