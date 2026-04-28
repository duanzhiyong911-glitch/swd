package com.swd.ljdw.protocol.config.threadPool;

import org.apache.skywalking.apm.toolkit.trace.RunnableWrapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;

@Component
public class CustomThreadPoolBuilder {

    public static ThreadPoolTaskExecutor buildThreadPool(Integer corePoolSize,
                                                  Integer maxPoolSize,
                                                  Integer queueSize,
                                                  String threadNamePrefix,
                                                  RejectedExecutionHandler rejectedExecutionHandler){
        return buildThreadPool(corePoolSize, maxPoolSize, queueSize, threadNamePrefix, null, rejectedExecutionHandler);
    }

    public static ThreadPoolTaskExecutor buildThreadPool(Integer corePoolSize,
                                                  Integer maxPoolSize,
                                                  Integer queueSize,
                                                  String threadNamePrefix,
                                                  Integer keepAliveSeconds,
                                                  RejectedExecutionHandler rejectedExecutionHandler) {
        return buildThreadPool(corePoolSize, maxPoolSize, queueSize, threadNamePrefix, keepAliveSeconds, null, rejectedExecutionHandler);
    }

    public static ThreadPoolTaskExecutor buildThreadPool(Integer corePoolSize,
                                                  Integer maxPoolSize,
                                                  Integer queueSize,
                                                  String threadNamePrefix,
                                                  Integer keepAliveSeconds,
                                                  ThreadFactory threadFactory,
                                                  RejectedExecutionHandler rejectedExecutionHandler){
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        if (Objects.nonNull(corePoolSize)) {
            executor.setCorePoolSize(corePoolSize);
        }
        if (Objects.nonNull(maxPoolSize)) {
            executor.setMaxPoolSize(maxPoolSize);
        }
        if (Objects.nonNull(queueSize)) {
            executor.setQueueCapacity(queueSize);
        }
        if (Objects.nonNull(threadNamePrefix)) {
            executor.setThreadNamePrefix(threadNamePrefix);
        }
        if (Objects.nonNull(rejectedExecutionHandler)) {
            executor.setRejectedExecutionHandler(rejectedExecutionHandler);
        }
        if (Objects.nonNull(keepAliveSeconds)) {
            executor.setKeepAliveSeconds(keepAliveSeconds);
        }
        if (Objects.nonNull(threadFactory)) {
            executor.setThreadFactory(threadFactory);
        }
        executor.setTaskDecorator(RunnableWrapper::of);
        executor.initialize();
        return executor;
    }

}
