package com.swd.ljdw.pay;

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
import org.springframework.context.annotation.FilterType;

/**
 * 支付服务启动类
 * @author ivanhuang
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
@EnableFeignClients(basePackages = "com.swd.ljdw.api")
@ComponentScan(
        basePackages = {"com.swd.ljdw.pay", "com.swd.ljdw.commons.service.translation"},
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = RuleConfig.class)
)
@RibbonClients(defaultConfiguration = {RuleConfig.class, RibbonNacosListenerConfiguration.class})
//@EnableRabbit
public class PayApplication {

    public static void main( String[] args )
    {
        SpringApplication.run(PayApplication.class, args);
    }
}
