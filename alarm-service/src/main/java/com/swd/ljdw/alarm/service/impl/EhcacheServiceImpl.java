package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.constant.EhcacheConstant;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.EhcacheService;
import lombok.extern.slf4j.Slf4j;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

@Slf4j
@Service
public class EhcacheServiceImpl implements EhcacheService {
	@Resource
	@Qualifier("netCacheManager")
	private CacheManager ehcacheManager;
	
	@Override
	public void put(Object key, Object value) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALARM_CACHE);
		cache.put(new Element(key, value));
	}

	@Override
	public Object get(Object key) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALARM_CACHE);
		Element e = cache.get(key);
		if (e == null) {
			return null;
		}
		return e.getObjectValue();
	}
	
	@Override
	public Boolean getLock(String key) {
		Cache lockCache = ehcacheManager.getCache(EhcacheConstant.LOCK_CACHE);
		Element e = lockCache.putIfAbsent(new Element(key, System.currentTimeMillis()));
		if (null == e) {
			return true;
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void addPositionCache(String imei, PositionDto position) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALARM_CACHE);
		String key = "list."+imei;
		boolean keyLock = true;
		try {
			keyLock = cache.tryWriteLockOnKey(key, 100);
			if(!keyLock) {
				log.warn("imei={}未获得并发锁，丢弃数据={}", imei, position);
				return;
			}
			List<PositionDto> posList = new LinkedList<>();
			posList.add(position);
			Element element = cache.putIfAbsent(new Element(key, posList));
			if(element==null) {
				return;
			}
			posList = (LinkedList<PositionDto>)cache.get(key).getObjectValue();
			posList.add(position);
			cache.put(new Element(key, posList));
		} catch (Exception e) {
			log.error("addPositionCache异常", e);
		}finally {
			if(keyLock) {
				try {
					cache.releaseWriteLockOnKey(key);
				} catch (Exception e2) {
					//获取锁异常，尝试释放锁
					log.error("addPositionCache释放锁异常", e2);
				}
			}
		}
		
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<PositionDto> getAllPositionCache(String imei) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALARM_CACHE);
		String key = "list."+imei;
		boolean keyLock = true;
		try {
			keyLock = cache.tryWriteLockOnKey(key, 100);
			if(!keyLock) {
				log.warn("getAllPositionCache未获得锁，imei={}", imei);
				return null;
			}
			Element element = cache.removeAndReturnElement(key);
			if(element==null) {
				return null;
			}
			List<PositionDto> posList = ((LinkedList<PositionDto>)element.getObjectValue());
			return posList;
		} catch (InterruptedException e) {
			log.error("getAllPositionCache获取锁异常", e);
			return null;
		}finally {
			if(keyLock) {
				try {
					cache.releaseWriteLockOnKey(key);
				} catch (Exception e2) {
					log.error("getAllPositionCache释放锁异常", e2);
				}
			}
		}
	}
	
	@Override
	public void releaseLock(String key) {
		Cache lockCache = ehcacheManager.getCache(EhcacheConstant.LOCK_CACHE);
		lockCache.remove(key);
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
	public void put(String cacheName, Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds) {
		Cache cache = ehcacheManager.getCache(cacheName);
		cache.put(new Element(key, value, timeToIdleSeconds, timeToLiveSeconds));
	}

	@Override
	public void put(String cacheName, Object key, Object value) {
		Cache cache = ehcacheManager.getCache(cacheName);
		cache.put(new Element(key, value));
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
	public <K,T> T getOrDefault(String cacheName, K key, Function<K, T> function, int timeToIdleSeconds, int timeToLiveSeconds) {
		Object cacheObject = get(cacheName, key);
		if (cacheObject == EhcacheConstant.ABSENT) {
			return null;
		} else if (Objects.nonNull(cacheObject)) {
			//noinspection unchecked
			return (T) cacheObject;
		}

		T value = function.apply(key);
		put(cacheName, key,
				Objects.isNull(value) ? EhcacheConstant.ABSENT : value,
				timeToIdleSeconds, timeToLiveSeconds);
		return value;
	}

	@Override
	public void removeBatch(List<Object> keys) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALARM_CACHE);
		cache.removeAll(keys);
	}
}
