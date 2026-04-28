package com.swd.ljdw.device.service;

import java.util.function.Function;

/**
 * @author LSY
 * @since 2023/5/27
 */
public interface EhcacheService {
    void put(String cacheName, Object key, Object value);
    void put(String cacheName, Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds);

    Object get(String cacheName, Object key);

    <K,T> T getOrDefault(String cacheName, K key, Function<K, T> function);
    Object getOrDefault(String cacheName, Object key, Function<Object, Object> function, int timeToIdleSeconds, int timeToLiveSeconds);

    Object get(Object key);

    void put(Object key, Object value);

}
