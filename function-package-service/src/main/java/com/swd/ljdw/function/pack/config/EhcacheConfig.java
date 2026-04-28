package com.swd.ljdw.function.pack.config;

import net.sf.ehcache.CacheManager;
import org.springframework.cache.ehcache.EhCacheCacheManager;
import org.springframework.cache.ehcache.EhCacheManagerFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;

/**
 * Ehcache配置类
 * @author ivanhuang
 */
@Configuration
public class EhcacheConfig {

    @Bean("netCacheManager")
    public CacheManager netCacheManager(EhCacheManagerFactoryBean bean) {
        return bean.getObject();
    }

    @Bean("ehCacheCacheManager")
    @Primary
    public org.springframework.cache.CacheManager cacheManager(EhCacheManagerFactoryBean bean) {
        EhCacheCacheManager ehCacheCacheManager = new EhCacheCacheManager();
        ehCacheCacheManager.setCacheManager(bean.getObject());
        return ehCacheCacheManager;
    }

    @Bean
    public EhCacheManagerFactoryBean ehCacheManagerFactoryBean() {
        EhCacheManagerFactoryBean cacheManagerFactoryBean = new EhCacheManagerFactoryBean();
        cacheManagerFactoryBean.setConfigLocation(new ClassPathResource("ehcache.xml"));
        cacheManagerFactoryBean.setShared(true);
        return cacheManagerFactoryBean;
    }

}
