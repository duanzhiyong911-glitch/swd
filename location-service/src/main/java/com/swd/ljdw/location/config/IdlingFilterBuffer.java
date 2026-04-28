package com.swd.ljdw.location.config;

import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * 怠速统计过滤 名单
 * @author saiuna
 * @Date: 2021/4/29  15:25
 */
@Component
@Slf4j
public class IdlingFilterBuffer {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static IdlingFilterBuffer instance = new IdlingFilterBuffer();

    private static Map<String, String> filterMap = new HashMap<>();

    private IdlingFilterBuffer() {

    }

    @PostConstruct
    public void init(){
        instance = this;
        instance.redisTemplate = this.redisTemplate;
        HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
        Map<String, String> map = hashOperations.entries(RedisConstant.REDIS_IDLING_USER);

        if (map != null) {
            filterMap = hashOperations.entries(RedisConstant.REDIS_IDLING_USER);
            log.info("--------------怠速过滤用户已添加至缓存， 总数为 {}", filterMap.size());
        } else {
            log.info("怠速过滤用户 不存在于 redis中----------------------------");
        }
    }

    /***
     * 刷新字典
     */
    public void refresh () {
        HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
        filterMap = hashOperations.entries(RedisConstant.REDIS_IDLING_USER);
    }

    public Map<String, String> getFilterMap() {
        return filterMap;
    }

    public boolean containsKey(String userId) {
        return filterMap.containsKey(userId);
    }

    public static IdlingFilterBuffer getInstance() {
        return instance;
    }

    public void add (String key) {
        HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
        hashOperations.put(RedisConstant.REDIS_IDLING_USER, key, key);
    }

    public void del(String key) {
        HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
        hashOperations.delete(RedisConstant.REDIS_IDLING_USER, key);
    }
}
