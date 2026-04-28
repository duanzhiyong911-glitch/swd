package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

import java.util.List;
import java.util.function.Function;

public interface EhcacheService {

	void put(Object key, Object value);

	Object get(Object key);

	void releaseLock(String key);

	Boolean getLock(String key);

	void addPositionCache(String key, PositionDto position);

	List<PositionDto> getAllPositionCache(String key);

	Object get(String cacheName, Object key);

	void put(String cacheName, Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds);

	void put(String cacheName, Object key, Object value);

	<K,T> T getOrDefault(String cacheName, K key, Function<K, T> function);
	<K,T> T getOrDefault(String cacheName, K key, Function<K, T> function, int timeToIdleSeconds, int timeToLiveSeconds);

	void removeBatch(List<Object> keys);
}
