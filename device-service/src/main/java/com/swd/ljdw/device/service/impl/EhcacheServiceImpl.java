package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.device.constant.EhcacheConstant;
import com.swd.ljdw.device.service.EhcacheService;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * @author LSY
 * @since 2023/5/27
 */
@Service("ehcacheService")
public class EhcacheServiceImpl implements EhcacheService {

    @Resource
    @Qualifier("netCacheManager")
    private CacheManager ehcacheManager;

    @Override
    public void put(String cacheName, Object key, Object value) {
        Cache cache = ehcacheManager.getCache(cacheName);
        cache.put(new Element(key, value));
    }

    @Override
    public void put(String cacheName, Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds) {
        Cache cache = ehcacheManager.getCache(cacheName);
        cache.put(new Element(key, value, timeToIdleSeconds, timeToLiveSeconds));
    }

    @Override
    public Object get(String cacheName, Object key) {
        return Optional.ofNullable(ehcacheManager)
                .map(manager -> manager.getCache(cacheName))
                .map(cache -> cache.get(key))
                .map(Element::getObjectValue)
                .orElse(null);
    }

    @Override
    public <K,T> T getOrDefault(String cacheName, K key, Function<K, T> function) {
        Object cacheObject = get(cacheName, key);
        if (cacheObject == EhcacheConstant.ABSENT) {
            return null;
        } else if (Objects.nonNull(cacheObject)) {
            //noinspection unchecked
            return (T) cacheObject;
        }

        T value = function.apply(key);
        put(cacheName, key,
                Objects.isNull(value) ? EhcacheConstant.ABSENT : value);
        return value;
    }

    @Override
    public Object getOrDefault(String cacheName, Object key, Function<Object, Object> function, int timeToIdleSeconds, int timeToLiveSeconds) {
        Object cacheObject = get(cacheName, key);
        if (cacheObject == EhcacheConstant.ABSENT) {
            return null;
        } else if (Objects.nonNull(cacheObject)) {
            return cacheObject;
        }

        Object value = function.apply(key);
        put(cacheName, key,
                Objects.isNull(value) ? EhcacheConstant.ABSENT : value,
                timeToIdleSeconds, timeToLiveSeconds);
        return value;
    }

    @Override
    public Object get(Object key) {
        Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
        Element e = cache.get(key);
        if (e == null) {
            return null;
        }
        return e.getObjectValue();
    }

    @Override
    public void put(Object key, Object value) {
        Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
        cache.put(new Element(key, value));
    }

}
