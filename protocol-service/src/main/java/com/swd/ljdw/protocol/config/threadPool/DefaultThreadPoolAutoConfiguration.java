package com.swd.ljdw.protocol.config.threadPool;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class DefaultThreadPoolAutoConfiguration {

    @Bean("defaultThreadPool")
    public ThreadPoolTaskExecutor defaultThreadPool(){
        return CustomThreadPoolBuilder.buildThreadPool(
                DefaultThrealPoolProperties.coreThreads,
                DefaultThrealPoolProperties.maxThread,
                DefaultThrealPoolProperties.queueSize,
                "default-sass-pool-",
                new ThreadPoolExecutor.AbortPolicy());
    }
}
