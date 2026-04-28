//package com.swd.ljdw.function.pack.config;
//
//import com.netflix.loadbalancer.BestAvailableRule;
//import com.netflix.loadbalancer.IRule;
//import com.netflix.loadbalancer.RetryRule;
//import feign.Retryer;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.cloud.client.loadbalancer.LoadBalanced;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * 负载均衡和重试配置类
// * 客户端负载均衡：RetryRule 先按轮询，如果获取服务失败则再制定时间内回进行重试，获取可用服务
// * 重试机制：
// * @author ivanhuang
// */
//@Slf4j
//@Configuration
//public class RuleConfig {
//
//    /**
//     * RetryRule 先按轮询，如果获取服务失败则再制定时间内回进行重试，获取可用服务
//     * 重试间隔时间：1s
//     * 最大重试间隔时间：3s
//     * 最大重试次数：3
//     * @return
//     */
////    @Bean
////    @LoadBalanced
////    public IRule myRule(){
////        return new RetryRule();
////    }
////
////    @Bean
////    public Retryer retryer(){
////        return new Retryer.Default(1000, 3000, 3);
////    }
//
//
//    /**
//     * 最小连接数策略，也叫最小并发数策略，它是遍历服务提供者列表，选取连接数最小的⼀个服务实例。
//     * 如果有相同的最小连接数，那么会调用轮询策略进行选取。
//     * @return
//     */
//    @Bean
//    @LoadBalanced
//    public IRule myRule(){
//        return new BestAvailableRule();
//    }
//}
