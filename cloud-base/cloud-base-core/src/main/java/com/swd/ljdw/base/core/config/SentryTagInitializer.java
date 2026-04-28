package com.swd.ljdw.base.core.config;

import io.sentry.Sentry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * sentry初始化：在应用启动时设置tag
 *
 * @author huangjd
 * @date 2025/10/20 15:26
 */
@Component
public class SentryTagInitializer implements ApplicationRunner {

    @Value("${spring.application.name:unknown-service}")
    private String appName;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 设置全局 Tag：所有后续事件都会带上 service.name = your-app-name
        Sentry.setTag("service.name", appName);

        // 也可以设置其他标签，如 version、cluster 等
        // Sentry.setTag("version", "1.2.3");
    }
}
