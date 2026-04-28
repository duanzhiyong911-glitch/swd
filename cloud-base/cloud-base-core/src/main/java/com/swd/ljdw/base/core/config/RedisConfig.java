//package com.swd.ljdw.base.core.config;
//
//import com.fasterxml.jackson.annotation.JsonAutoDetect;
//import com.fasterxml.jackson.annotation.PropertyAccessor;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import io.lettuce.core.ReadFrom;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.cache.CacheManager;
//import org.springframework.cache.annotation.CachingConfigurerSupport;
//import org.springframework.cache.interceptor.KeyGenerator;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.env.Environment;
//import org.springframework.data.redis.cache.RedisCacheConfiguration;
//import org.springframework.data.redis.cache.RedisCacheManager;
//import org.springframework.data.redis.cache.RedisCacheWriter;
//import org.springframework.data.redis.connection.RedisClusterConfiguration;
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//import org.springframework.data.redis.connection.RedisPassword;
//import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
//import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
//import org.springframework.data.redis.serializer.RedisSerializationContext;
//import org.springframework.data.redis.serializer.StringRedisSerializer;
//
//import java.lang.reflect.Method;
//import java.time.Duration;
//
///**
// * Lettuce 配置类
// * @author ivanhuang
// */
//@Slf4j
//@Configuration
//public class RedisConfig extends CachingConfigurerSupport {
//
//    private final PrefixRedisSerializer keyStringSerializer;
//
//    @Autowired
//    public RedisConfig(Environment environment) {
//        this.keyStringSerializer = new PrefixRedisSerializer(environment);
//    }
//
//    @Value("${spring.redis.cluster.nodes}")
//    private String clusterNodes;
//
//    @Value("${spring.redis.cluster.max-redirects}")
//    private int maxRedirects;
//
//    @Value("${spring.redis.cluster.password}")
//    private String password;
//
//    @Value("${spring.redis.timeout:2000}") // 默认超时时间为 2000 毫秒
//    private long timeout;
//
//
//    /**
//     * 自定义缓存key的生成策略。默认的生成策略是看不懂的(乱码内容) 通过Spring 的依赖注入特性进行自定义的配置注入并且此类是一个配置类可以更多程度的自定义配置
//     *
//     * @return
//     */
//    @Bean
//    @Override
//    public KeyGenerator keyGenerator() {
//        return new KeyGenerator() {
//            @Override
//            public Object generate(Object target, Method method, Object... params) {
//                StringBuilder sb = new StringBuilder();
//                sb.append(target.getClass().getName());
//                sb.append(method.getName());
//                for (Object obj : params) {
//                    sb.append(obj.toString());
//                }
//                return sb.toString();
//            }
//        };
//    }
//
//    /**
//     * 缓存配置管理器
//     */
//    @Bean
//    public CacheManager cacheManager(RedisConnectionFactory factory) {
//        //以锁写入的方式创建RedisCacheWriter对象
//        RedisCacheWriter writer = RedisCacheWriter.lockingRedisCacheWriter(factory);
//        /*
//        设置CacheManager的Value序列化方式为JdkSerializationRedisSerializer,
//        但其实RedisCacheConfiguration默认就是使用
//        StringRedisSerializer序列化key，
//        JdkSerializationRedisSerializer序列化value,
//        所以以下注释代码就是默认实现，没必要写，直接注释掉
//         */
//        // RedisSerializationContext.SerializationPair pair = RedisSerializationContext.SerializationPair.fromSerializer(new JdkSerializationRedisSerializer(this.getClass().getClassLoader()));
//        // RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig().serializeValuesWith(pair);
//        //创建默认缓存配置对象
//        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig().serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(keyStringSerializer));
//        RedisCacheManager cacheManager = new RedisCacheManager(writer, config);
//        log.info("RedisCacheManager加载完成");
//        return cacheManager;
//    }
//
//    /**
//     * RedisTemplate
//     */
//    @Bean
//    public RedisTemplate<String,Object> redisTemplate(RedisConnectionFactory factory){
//        RedisTemplate<String,Object> template = new RedisTemplate <>();
//        template.setConnectionFactory(factory);
//
//        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer(Object.class);
//        ObjectMapper om = new ObjectMapper();
//        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
//        jackson2JsonRedisSerializer.setObjectMapper(om);
//
//        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
//        // key采用String的序列化方式
//        template.setKeySerializer(keyStringSerializer);
//        // hash的key也采用String的序列化方式
//        template.setHashKeySerializer(stringRedisSerializer);
//        // value序列化方式采用jackson
//        template.setValueSerializer(jackson2JsonRedisSerializer);
//        // hash的value序列化方式采用jackson
//        template.setHashValueSerializer(jackson2JsonRedisSerializer);
//        template.afterPropertiesSet();
//
//        return template;
//    }
//
//    /**
//     * RedisTemplate
//     */
//    @Bean
//    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory){
//        StringRedisTemplate template = new StringRedisTemplate();
//        template.setConnectionFactory(factory);
//
//        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer(Object.class);
//        ObjectMapper om = new ObjectMapper();
//        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
//        jackson2JsonRedisSerializer.setObjectMapper(om);
//
//        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
//        // key采用String的序列化方式
//        template.setKeySerializer(keyStringSerializer);
//        // hash的key也采用String的序列化方式
//        template.setHashKeySerializer(stringRedisSerializer);
//        // value序列化方式采用jackson
//        // template.setValueSerializer(jackson2JsonRedisSerializer);
//        // hash的value序列化方式采用jackson
//        // template.setHashValueSerializer(jackson2JsonRedisSerializer);
//        template.afterPropertiesSet();
//
//        return template;
//    }
//
//    /**
//     * 配置 RedisConnectionFactory
//     */
//    @Bean
//    public RedisConnectionFactory redisConnectionFactory() {
//        // 解析集群节点配置
//        String[] nodes = clusterNodes.split(",");
//        RedisClusterConfiguration clusterConfig = new RedisClusterConfiguration();
//        for (String node : nodes) {
//            String[] parts = node.split(":");
//            clusterConfig.clusterNode(parts[0], Integer.parseInt(parts[1]));
//        }
//        clusterConfig.setMaxRedirects(maxRedirects);
//        clusterConfig.setPassword(RedisPassword.of(password));
//
//        // 配置 Lettuce 客户端，优先从从节点读取
//        LettuceClientConfiguration clientConfig = LettuceClientConfiguration.builder()
//                .readFrom(ReadFrom.REPLICA_PREFERRED)
//                .commandTimeout(Duration.ofMillis(timeout)) // 设置命令超时时间
//                .build();
//
//        // 创建 LettuceConnectionFactory
//        LettuceConnectionFactory factory = new LettuceConnectionFactory(clusterConfig, clientConfig);
//        return factory;
//    }
//
//}
