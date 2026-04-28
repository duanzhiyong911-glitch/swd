package com.swd.ljdw.protocol.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Lettuce 配置类
 * @author ivanhuang
 */
@Slf4j
@Configuration
public class ToCRedisConfig extends AbstractRedisConfig {

    public static final String TEMPLATE = "toCRedisTemplate";

    public ToCRedisConfig(@Qualifier("toCRedisProperties") RedisProperties properties) {
        super(properties);
    }

    @Bean
    public LettuceClientConfiguration toCRedisClientConfiguration() {
        LettucePoolingClientConfiguration.LettucePoolingClientConfigurationBuilder builder = LettucePoolingClientConfiguration.builder();
        if (getProperties().getTimeout() != null) {
            builder.commandTimeout(getProperties().getTimeout());
        }
        return builder.build();
    }

    @Bean
    public LettuceConnectionFactory toCRedisConnectionFactory() {
        if (getSentinelConfig() != null) {
            if (getClusterConfiguration() != null) {
                log.warn("found Redis sentinel and cluster config, ignore cluster config");
            }
            return new LettuceConnectionFactory(getSentinelConfig(), toCRedisClientConfiguration());
        }
        if (getClusterConfiguration() != null) {
            return new LettuceConnectionFactory(getClusterConfiguration(), toCRedisClientConfiguration());
        }
        return new LettuceConnectionFactory(getStandaloneConfig(), toCRedisClientConfiguration());
    }

    @Bean(TEMPLATE)
    public StringRedisTemplate toCRedisTemplate(){
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(toCRedisConnectionFactory());
        return template;
    }

}
