package com.swd.ljdw.protocol.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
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
public class SaasRedisConfig extends AbstractRedisConfig {
    
    private final PrefixRedisSerializer keyStringSerializer;

    public static final String TEMPLATE = "saasRedisTemplate";
    
    @Autowired
    public SaasRedisConfig(@Qualifier("saasRedisProperties") RedisProperties properties, Environment environment) {
        super(properties);
        this.keyStringSerializer = new PrefixRedisSerializer(environment);
    }

    @Bean
    public LettuceClientConfiguration saasRedisClientConfiguration() {
        LettucePoolingClientConfiguration.LettucePoolingClientConfigurationBuilder builder = LettucePoolingClientConfiguration.builder();
        if (getProperties().getTimeout() != null) {
            builder.commandTimeout(getProperties().getTimeout());
        }
        return builder.build();
    }

    @Bean
    public LettuceConnectionFactory saasRedisConnectionFactory() {
        if (getSentinelConfig() != null) {
            if (getClusterConfiguration() != null) {
                log.warn("found Redis sentinel and cluster config, ignore cluster config");
            }
            return new LettuceConnectionFactory(getSentinelConfig(), saasRedisClientConfiguration());
        }
        if (getClusterConfiguration() != null) {
            return new LettuceConnectionFactory(getClusterConfiguration(), saasRedisClientConfiguration());
        }
        return new LettuceConnectionFactory(getStandaloneConfig(), saasRedisClientConfiguration());
    }

    @Bean(TEMPLATE)
    @Primary
    @Order(-1)
    public StringRedisTemplate saasRedisTemplate(){
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(saasRedisConnectionFactory());

        // key采用String的序列化方式
        template.setKeySerializer(keyStringSerializer);

        return template;
    }

}
