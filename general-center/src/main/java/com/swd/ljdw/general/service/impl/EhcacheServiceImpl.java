package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.general.service.EhcacheService;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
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

}
