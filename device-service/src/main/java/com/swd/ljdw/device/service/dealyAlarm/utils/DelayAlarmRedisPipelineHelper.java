package com.swd.ljdw.device.service.dealyAlarm.utils;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.impl.RedisServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Redis Pipeline 操作助手类
 * 用于批量处理延迟告警的 Redis 操作
 * @author xJh
 * @date 2025/7/3
 */
@Slf4j
@Component
public class DelayAlarmRedisPipelineHelper {


    @Autowired
    private RedisService redisService;

    /**
     * 批量获取到期的延迟告警
     * @param queueKey Redis队列key
     * @param maxScore 最大分数（当前时间戳）
     * @param offset 偏移量
     * @param count 获取数量
     * @return 到期的告警集合
     */
    public Set<String> batchGetExpiredAlarms(String queueKey, double maxScore, long offset, long count) {
        return redisService.zRangeByScore(queueKey, 0, maxScore, offset, count);
    }

    /**
     * 批量移除告警
     * @param queueKey Redis队列key
     * @param alarms 要移除的告警列表
     */
    public void batchRemoveAlarms(String queueKey, List<String> alarms) {
        redisService.zRemove(queueKey, alarms);
    }

    /**
     * 批量添加延迟告警
     * @param queueKey Redis队列key
     * @param alarms 要添加的告警列表
     */
    public void batchAddAlarms(String queueKey, List<DelayAlarmInfo> alarms) {
        List<RedisServiceImpl.ZSetItem> items = alarms.stream()
                .map(alarm -> {
                    String alarmJson = JSON.toJSONString(alarm);
                    double score = System.currentTimeMillis() + alarm.getDelayMinutes() * 60 * 1000L;
                    return new RedisServiceImpl.ZSetItem(alarmJson, score);
                })
                .collect(Collectors.toList());
        redisService.zAdd(queueKey, items);
    }

    /**
     * 获取队列大小
     * @param queueKey Redis队列key
     * @return 队列大小
     */
    public Long getQueueSize(String queueKey) {
        return redisService.zSize(queueKey);
    }

    /**
     * 清理过期告警
     * @param queueKey Redis队列key
     * @param maxScore 最大分数（当前时间戳）
     */
    public void cleanExpiredAlarms(String queueKey, double maxScore) {
        redisService.zRemoveRangeByScore(queueKey, 0, maxScore);
    }

} 