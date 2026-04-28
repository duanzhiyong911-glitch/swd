package com.swd.ljdw.location.consumer.service;

import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.po.PhonePosition;

import java.util.List;

public interface EhcacheService {

	void put(Object key, Object value);

	void put(String cacheName, Object key, Object value);

	Object get(Object key);

	Object get(String cacheName, Object key);

	void remove(Object key);

	Boolean getLock(String key, Long seconds);

	void releaseLock(String key);

	Boolean getLock(String key);

	void addPositionCache(String key, GwPosition position);

	List<GwPosition> getAllPositionCache(String key);

	void addPhonePositionCache(String key, PhonePosition phonePosition);

	List<PhonePosition> getAllPhonePositionCache(String key);

	
}
