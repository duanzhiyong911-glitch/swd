package com.swd.ljdw.base.core.config;

import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SentinelServersConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * Redisson 配置类
 * @author ivanhuang
 */
@Slf4j
@Configuration
public class RedissonConfig {

    @Value("${redisson.schemaPrefix}")
    private String schemaPrefix;
    private RedisProperties redisProperties;

    public RedissonConfig(RedisProperties redisProperties) {
        this.redisProperties = redisProperties;
    }

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        // 根据实际部署模式选择合适的配置方式
        if (isSentinel(redisProperties)) {
            configureSentinel(config, redisProperties);
        } else if (isCluster(redisProperties)) {
            configureCluster(config, redisProperties);
        } else {
            // 默认为单服务器模式
            configureSingleServer(config, redisProperties);
        }

        try {
            return Redisson.create(config);
        } catch (Exception e) {
            log.error("创建Redisson客户端失败", e);
            return null;
        }
    }

    /**
     * 判断是否为哨兵模式
     * @param redisProperties
     * @return
     */
    private boolean isSentinel(RedisProperties redisProperties) {
        RedisProperties.Sentinel sentinel = redisProperties.getSentinel();
        if (Objects.nonNull(sentinel)) {
            log.info("redis is sentinel mode");
            return true;
        }
        return false;
    }

    /**
     * 判断是否为集群模式
     * @param redisProperties
     * @return
     */
    private boolean isCluster(RedisProperties redisProperties) {
        RedisProperties.Cluster cluster = redisProperties.getCluster();
        if (Objects.nonNull(cluster)) {
            log.info("redis is cluster mode");
            return true;
        }
        return false;
    }

    private void configureSingleServer(Config config, RedisProperties redisProperties) {
        String url = "redis://" + redisProperties.getHost() + ":" + redisProperties.getPort();
        config.useSingleServer()
                .setAddress(url)
                .setPassword(redisProperties.getPassword())
                .setDatabase(redisProperties.getDatabase());
    }

    private void configureSentinel(Config config, RedisProperties redisProperties) {
        // mymaster
        String masterName = redisProperties.getSentinel().getMaster();
        // 127.0.0.1:26389,127.0.0.1:26379
        List<String> nodes = redisProperties.getSentinel().getNodes();
        String password = redisProperties.getPassword();
        // 声明一个配置类
        SentinelServersConfig sentinelServersConfig = config.useSentinelServers();
        // 扫描间隔
        sentinelServersConfig.setScanInterval(2000);
        // 判断密码
        if (!StringUtils.isEmpty(password)) {
            sentinelServersConfig.setPassword(password);
        }
        sentinelServersConfig.setMasterName(masterName);
        String[] nodeArr = nodes.toArray(new String[nodes.size()]);
        for (int i = 0; i < nodeArr.length; i++) {
            nodeArr[i] = schemaPrefix + nodeArr[i];
        }
        // 添加redis节点
        sentinelServersConfig.addSentinelAddress(nodeArr);
    }

    private void configureCluster(Config config, RedisProperties redisProperties) {
        List<String> nodes = redisProperties.getCluster().getNodes();
        String password = redisProperties.getPassword();
        ClusterServersConfig clusterServersConfig = config.useClusterServers();
        clusterServersConfig.setScanInterval(2000);
        if (!StringUtils.isEmpty(password)) {
            clusterServersConfig.setPassword(password);
        }
        nodes.forEach(node -> {
            clusterServersConfig.addNodeAddress(schemaPrefix + node);
        });
    }

}
