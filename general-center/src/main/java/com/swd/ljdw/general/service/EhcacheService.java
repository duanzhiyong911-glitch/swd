package com.swd.ljdw.general.service;

import java.util.function.Function;

/**
 * @author LSY
 * @since 2023/5/27
 */
public interface EhcacheService {
    void put(String cacheName, Object key, Object value);
    void put(String cacheName, Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds);

    Object get(String cacheName, Object key);

}
