package com.swd.ljdw.base.core.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.serializer.StringRedisSerializer;


/**
 * @Description PrefixRedisSerializer
 * @Author wangyi
 * @Date 2024-11-25
 */
@Slf4j
@Order
public class PrefixRedisSerializer extends StringRedisSerializer {
    
    private final String env;
    
    private static final String ENVIRONMENT = "spring.profiles.active";
   
    public PrefixRedisSerializer(Environment environment) {
        if (environment != null) {
            String env = environment.getProperty(ENVIRONMENT);
            if (!"test".equals(env) && !"dev".equals(env)) {
                this.env = env + ":";
                return;
            }
        }
        env = "";
    }
    
    /**
     * 序列化
     *
     * @param s key
     * @return 结果
     */
    @Override
    public byte[] serialize(String s) {
        if (s == null) {
            return new byte[0];
        }
        // 这里加上你需要加上的key前缀
        String realKey = env + s;
        return super.serialize(realKey);
    }

    /**
     * 反序列化
     *
     * @param bytes 数据
     * @return 结果
     */
    @Override
    public String deserialize(byte[] bytes) {
        String s = bytes == null ? null : new String(bytes);
        if (StringUtils.isBlank(s)) {
            return s;
        }
        int index = s.indexOf(env);
        if (index != -1) {
            return s.substring(env.length());
        }
        return s;
    }
    
}
