package com.swd.ljdw.multimedia.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class ThreadPoolConfig {

    private final static int AVAIL_PROCESSORS = Runtime.getRuntime().availableProcessors();
    private final AtomicInteger threadNumber = new AtomicInteger(1);

    @Bean(name = "voiceMergerLogExecutor")
    public ThreadPoolExecutor takeAddressThreadPool() {
        return new ThreadPoolExecutor(
                (AVAIL_PROCESSORS << 1) + 1,
                (AVAIL_PROCESSORS << 2) + 1,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(200),
                new ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        return new Thread(r, "voiceMergerLog-" + threadNumber.getAndIncrement());
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

}
