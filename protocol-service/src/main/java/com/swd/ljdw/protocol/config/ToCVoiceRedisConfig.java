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
public class ToCVoiceRedisConfig extends AbstractRedisConfig {

    public static final String TEMPLATE = "toCVoiceRedisTemplate";

    public ToCVoiceRedisConfig(@Qualifier("toCVoiceRedisProperties") RedisProperties properties) {
        super(properties);
    }

    @Bean
    public LettuceClientConfiguration toCVoiceRedisClientConfiguration() {
        LettucePoolingClientConfiguration.LettucePoolingClientConfigurationBuilder builder = LettucePoolingClientConfiguration.builder();
        if (getProperties().getTimeout() != null) {
            builder.commandTimeout(getProperties().getTimeout());
        }
        return builder.build();
    }

    @Bean
    public LettuceConnectionFactory toCVoiceRedisConnectionFactory() {
        if (getSentinelConfig() != null) {
            if (getClusterConfiguration() != null) {
                log.warn("found Redis sentinel and cluster config, ignore cluster config");
            }
            return new LettuceConnectionFactory(getSentinelConfig(), toCVoiceRedisClientConfiguration());
        }
        if (getClusterConfiguration() != null) {
            return new LettuceConnectionFactory(getClusterConfiguration(), toCVoiceRedisClientConfiguration());
        }
        return new LettuceConnectionFactory(getStandaloneConfig(), toCVoiceRedisClientConfiguration());
    }

    @Bean(TEMPLATE)
    public StringRedisTemplate toCVoiceRedisTemplate(){
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(toCVoiceRedisConnectionFactory());
        return template;
    }

}
