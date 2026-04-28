package com.swd.ljdw.gateway.config;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.client.config.NacosConfigService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.ehcache.EhCacheManagerFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.util.Properties;

@Configuration
public class SentinelNacosConfigService {

    @Value("${spring.cloud.nacos.server-addr}")
    private String serverAddr;

    @Value("${spring.cloud.nacos.sentinel-namespace}")
    private String namespace;

    // 添加用户名和密码配置
    @Value("${spring.cloud.nacos.username}")
    private String username;

    @Value("${spring.cloud.nacos.password}")
    private String password;


    @Bean
    public NacosConfigService nacosConfigService() throws NacosException {
        Properties properties = new Properties();
        properties.setProperty("namespace", namespace);
        // 添加 Nacos 服务器地址配置
        properties.setProperty("serverAddr", serverAddr); // 根据实际地址修改

        // 添加认证信息
        properties.setProperty("username", username);
        properties.setProperty("password", password);
        NacosConfigService nacosConfigService = new NacosConfigService(properties);
        return nacosConfigService;
    }
}
