package com.swd.ljdw.device;

import com.swd.ljdw.api.helper.BluetoothHelper;
import com.swd.ljdw.base.core.config.RibbonNacosListenerConfiguration;
import com.swd.ljdw.base.core.config.RuleConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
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
@EnableFeignClients(basePackages = "com.swd.ljdw.api")
@ComponentScan(
        basePackages = {"com.swd.ljdw.device", "com.zzc.treecache", "com.swd.ljdw.commons.service.translation",
                "com.swd.ljdw.base.core.annotation", "com.swd.ljdw.base.core.service", "com.swd.ljdw.api.helper"},
        excludeFilters = {@ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = RuleConfig.class),
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value = BluetoothHelper.class)
        }
)
@RibbonClients(defaultConfiguration = {RuleConfig.class, RibbonNacosListenerConfiguration.class})
public class DeviceApplication {

    public static void main( String[] args )
    {
        //test1 git pull
        SpringApplication.run(DeviceApplication.class, args);
    }
}
