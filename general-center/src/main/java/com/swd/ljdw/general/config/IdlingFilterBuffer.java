package com.swd.ljdw.general.config;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.general.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * 怠速统计过滤 名单
 * @author saiuna
 * @Date: 2021/4/29  15:25
 */
@Slf4j
@Component
public class IdlingFilterBuffer {
    @Autowired
    private RedisService redisService;

    //好饿啊，早知当初不学java了
    private static IdlingFilterBuffer instance = new IdlingFilterBuffer();

    private static Map<String, String> filterMap = new HashMap<>();

    private IdlingFilterBuffer() {

    }

    @PostConstruct
    public void init(){
        instance = this;
        instance.redisService = this.redisService;

        Map<String, String> map = redisService.getAll(RedisConstant.REDIS_IDLING_USER);
        if (map != null) {
            filterMap = redisService.getAll(RedisConstant.REDIS_IDLING_USER);
            log.info("--------------怠速过滤用户已添加至缓存， 总数为 {}", filterMap.size());
        } else {
            log.info("怠速过滤用户 不存在于 redis中----------------------------");
        }
    }

    /***
     * 刷新字典
     */
    public void refresh () {
        filterMap = redisService.getAll(RedisConstant.REDIS_IDLING_USER);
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
        redisService.set(RedisConstant.REDIS_IDLING_USER, key, key);
    }

    public void del(String key) {
        redisService.del(RedisConstant.REDIS_IDLING_USER, key);
    }
}
