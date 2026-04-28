package com.swd.ljdw.function.pack.config;//package com.swd.ljdw.base.core.config;

import com.swd.ljdw.base.core.service.PrometheusSentinelRegistry;
import io.prometheus.client.CollectorRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PrometheusConfiguration {

    @Bean
    public PrometheusSentinelRegistry prometheusSenRegistry(CollectorRegistry registry) {
        return new PrometheusSentinelRegistry(registry);
    }
}
