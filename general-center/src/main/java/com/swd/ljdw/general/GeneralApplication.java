package com.swd.ljdw.general;

import com.swd.ljdw.base.core.config.RibbonNacosListenerConfiguration;
import com.swd.ljdw.base.core.config.RuleConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.netflix.ribbon.RibbonClient;
import org.springframework.cloud.netflix.ribbon.RibbonClients;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.FilterType;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 设备服务启动类
 * @author ivanhuang
 */
@EnableScheduling
@EnableAspectJAutoProxy
@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
@EnableFeignClients(basePackages = {"com.swd.ljdw.api.feign","com.swd.ljdw.general.feign"})
@ComponentScan(
        basePackages = {"com.swd.ljdw.general",
                "com.swd.ljdw.commons.service.translation",
                "com.swd.ljdw.base.core.annotation",
                "com.swd.ljdw.base.core.handler",
                "com.swd.ljdw.base.core.service",
                "com.swd.ljdw.api.helper"
        },
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = RuleConfig.class)
)
@RibbonClients(defaultConfiguration = {RuleConfig.class, RibbonNacosListenerConfiguration.class})
public class GeneralApplication {

    public static void main( String[] args )
    {
        SpringApplication.run(GeneralApplication.class, args);
    }
}
