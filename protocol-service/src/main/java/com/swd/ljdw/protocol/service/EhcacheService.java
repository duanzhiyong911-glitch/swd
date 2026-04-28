package com.swd.ljdw.protocol.service;

import java.util.List;

public interface EhcacheService {

	void put(Object key, Object value);

	/**
	 * 缓存
	 * @param key 键
	 * @param value 值
	 * @param timeToIdleSeconds 最大空闲时间 0代表无限制
	 * @param timeToLiveSeconds 最大存活时间 0代表无限制
	 */
	void put(Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds);

	void putWithDelta(Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds);

	void putWithDelta(Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds, int delta);

	Object get(Object key);

	void remove(Object key);

//	boolean isKeyInCache(Object key);

	void put(String cacheName, Object key, Object value);

	Object get(String cacheName, Object key);

//	boolean isKeyInCache(String cacheName, Object key);

	void remove(String cacheName, Object key);

	void removeBatch(List<Object> keys);
	
}
