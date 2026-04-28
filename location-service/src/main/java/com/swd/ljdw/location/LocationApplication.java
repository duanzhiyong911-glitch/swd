package com.swd.ljdw.location;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.base.core.config.RibbonNacosListenerConfiguration;
import com.swd.ljdw.base.core.config.RuleConfig;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.netflix.ribbon.RibbonClient;
import org.springframework.cloud.netflix.ribbon.RibbonClients;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.EnableLoadTimeWeaving;
import org.springframework.context.annotation.FilterType;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 定位服务启动类
 * @author ivanhuang
 */
@ComponentScan(
        value = {
                "com.swd.ljdw.location",
                "com.zzc.treecache",
                "com.swd.ljdw.commons.service.translation",
                "com.swd.ljdw.base.core.annotation",
                "com.swd.ljdw.base.core.service",
                "com.swd.ljdw.api.helper"
        },
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = RuleConfig.class)
)
@EnableAspectJAutoProxy
@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
@EnableFeignClients(basePackages = "com.swd.ljdw.api.feign")
@RibbonClients(defaultConfiguration = {RuleConfig.class, RibbonNacosListenerConfiguration.class})
@Slf4j
public class LocationApplication {

    public static void main( String[] args )
    {
        log.info("cktest1-------------");
        ConfigurableApplicationContext application = SpringApplication.run(LocationApplication.class, args);
        Environment env = application.getEnvironment();
        String ip;
        try {
            ip = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
        String port = env.getProperty("server.port");
        String contextPath = env.getProperty("server.servlet.context-path");
        if(CharSequenceUtil.isBlank(contextPath)){
            contextPath="";
        }
        String appName = env.getProperty("spring.application.name");

        String msg = "\n---------------------------------------------------------------------------"
                + "\n\tApplication " + appName + " is running! Access URLs:"
                + "\n\tLocal: \t\thttp://localhost:" + port + contextPath
                + "\n\tExternal: \thttp://" + ip + ":" + port + contextPath
                + "\n\tSwagger: \thttp://" + ip + ":" + port + contextPath +  "/doc.html"
                + "\n---------------------------------------------------------------------------";

        log.info(msg);
    }
}
