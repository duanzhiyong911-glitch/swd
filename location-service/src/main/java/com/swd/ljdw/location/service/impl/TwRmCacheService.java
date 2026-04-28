package com.swd.ljdw.location.service.impl;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @Deprecated 搬到alarm服务处理
 */
@Deprecated
@Slf4j
@Service
public class TwRmCacheService {
    @Autowired
    private RedisService redisService;
    /**
     * 台湾锐猛车辆设备imei本地缓存
     */
    private LoadingCache<String, Set<String>> twRmCarImeiLocalCache;
    @Value("${consumer.tw.rm.car.local.cache.day:1}")
    private Integer twRmCarImeiLocalCacheDay;

//    @PostConstruct
    private void postConstruct() {
        initTwRmCarImeiLocalCache();
    }

    /**
     * 设备是否是台湾锐猛经销商imei
     */
    public boolean isTwRmImei(String imei) {
        return getTwRmCarImeiLocalCacheSet().contains(imei);
    }

    private Set<String> getTwRmCarImeiLocalCacheSet() {

        Set<String> imeiCacheSet = Collections.emptySet();
        try {
            if (Objects.nonNull(twRmCarImeiLocalCache)) {
                imeiCacheSet = twRmCarImeiLocalCache.get(RedisConstant.TW_RM_CAR_IMEI_CACHE_KEY);
            }
        } catch (Exception e) {
            log.error("加载台湾锐猛经销商车辆imei本地缓存失败", e);
        }

        //本地缓存失败，取redis缓存
        if (imeiCacheSet.isEmpty()) {
            imeiCacheSet = redisService.getSet(RedisConstant.TW_RM_CAR_IMEI_CACHE_KEY);
            if (org.springframework.util.CollectionUtils.isEmpty(imeiCacheSet)) {
                return Collections.emptySet();
            }
            twRmCarImeiLocalCache.put(RedisConstant.TW_RM_CAR_IMEI_CACHE_KEY, imeiCacheSet);
        }
        return imeiCacheSet;
    }

    /**
     * 初始化台湾锐猛经销商车辆设备imei本地缓存
     */
    private void initTwRmCarImeiLocalCache() {
        twRmCarImeiLocalCache = CacheBuilder
                .newBuilder()
                .maximumSize(32)
                .expireAfterWrite(twRmCarImeiLocalCacheDay, TimeUnit.DAYS)
                .build(new CacheLoader<String, Set<String>>() {
                    @NotNull
                    @Override
                    public Set<String> load(@NotNull String key) {
                        return getTwRmCarImeiLocalCacheSet();
                    }
                });
    }

}
