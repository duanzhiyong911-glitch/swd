package com.swd.ljdw.function.pack.config;

import com.dangdang.ddframe.job.reg.zookeeper.ZookeeperConfiguration;
import com.dangdang.ddframe.job.reg.zookeeper.ZookeeperRegistryCenter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ElasticJob 注册中心zk 配置类
 * @author ivanhuang
 */
@Slf4j
@Configuration
public class ElasticJobCenterConfig {
    @Bean(initMethod = "init")
    public ZookeeperRegistryCenter zkCenter(@Value("${elasticJob.zkUrl}") String zkUrl,
                                                          @Value("${elasticJob.namespace}") String namespace) {
        //zk的配置
        ZookeeperConfiguration zookeeperConfiguration = new ZookeeperConfiguration(zkUrl,namespace);
        //设置zk超时时间
        zookeeperConfiguration.setSessionTimeoutMilliseconds(10000);
        //创建注册中心
        ZookeeperRegistryCenter zookeeperRegistryCenter = new ZookeeperRegistryCenter(zookeeperConfiguration);
        return zookeeperRegistryCenter;
    }
}
