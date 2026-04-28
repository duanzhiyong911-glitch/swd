package com.swd.ljdw.base.core.config;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.cloud.nacos.NacosServiceManager;
import com.alibaba.cloud.nacos.ribbon.ConditionalOnRibbonNacos;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.NamingEvent;
import com.netflix.loadbalancer.DynamicServerListLoadBalancer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.netflix.ribbon.RibbonClientName;
import org.springframework.cloud.netflix.ribbon.SpringClientFactory;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Collections;

@Slf4j
@Configuration(proxyBeanMethods = false)
@ConditionalOnRibbonNacos
public class RibbonNacosListenerConfiguration {
    @RibbonClientName
    private String name = "client";

    @Resource
    private SpringClientFactory springClientFactory;

    @Resource
    private NacosServiceManager nacosServiceManager;

    @Resource
    private NacosDiscoveryProperties properties;

    @PostConstruct
    public void preprocess() {
        NamingService namingService = nacosServiceManager
                .getNamingService(properties.getNacosProperties());
        try {
            namingService.subscribe(name, properties.getGroup(),
                    Collections.singletonList(properties.getClusterName()), event -> {
                        if (event instanceof NamingEvent) {
                            // 获取 Ribbon 的负载均衡器
                            DynamicServerListLoadBalancer<?> loadBalancer = (DynamicServerListLoadBalancer<?>)
                                    springClientFactory.getLoadBalancer(name);
                            // 更新 Ribbon 的服务列表
                            loadBalancer.updateListOfServers();
                            log.info("namingService update servers success, name:{}, group:{}, cluster:{}", name, properties.getGroup(), properties.getClusterName());
                        }
                    });
            log.info("namingService subscribe succeed, name:{}, group:{}, cluster:{}", name, properties.getGroup(), properties.getClusterName());
        }
        catch (Exception e) {
            log.error("namingService subscribe failed, name:{}, group:{}, cluster:{}", name, properties.getGroup(), properties.getClusterName(), e);
        }
    }
}
