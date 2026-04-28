package com.swd.ljdw.base.core.config;

import com.netflix.loadbalancer.BestAvailableRule;
import com.netflix.loadbalancer.IRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 负载均衡和重试配置类
 * 客户端负载均衡：RetryRule 先按轮询，如果获取服务失败则再制定时间内回进行重试，获取可用服务
 * 重试机制：
 * @author ivanhuang
 */
@Slf4j
@Configuration
public class RuleConfig {

    /**
     * RetryRule 先按轮询，如果获取服务失败则再制定时间内回进行重试，获取可用服务
     * 重试间隔时间：1s
     * 最大重试间隔时间：3s
     * 最大重试次数：3
     * @return
     */
//    @Bean
//    @LoadBalanced
//    public IRule myRule(){
//        return new RetryRule();
//    }
//
//    @Bean
//    public Retryer retryer(){
//        return new Retryer.Default(1000, 3000, 3);
//    }

    @Bean
    @LoadBalanced //Ribbon 是客户端负载均衡的工具；
    public RestTemplate getRestTemplate()
    {
        return new RestTemplate();
    }

    @Bean
//    @LoadBalanced
    public IRule myRule(){
        return new BestAvailableRule();
    }
}
