package com.swd.ljdw.protocol.service.impl;

import com.swd.ljdw.protocol.constant.EhcacheConstant;
import com.swd.ljdw.protocol.service.EhcacheService;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service("ehcacheService")  
public class EhcacheServiceImpl implements EhcacheService {

	@Autowired
    @Qualifier("netCacheManager")
	private CacheManager ehcacheManager;

	@Override
	public void putWithDelta(Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds) {
		putWithDelta(key, value, timeToIdleSeconds, timeToLiveSeconds, EhcacheConstant.DEFAULT_DELTA_FACTOR);
	}

	@Override
	public void putWithDelta(Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds, int delta) {
		Assert.isTrue(delta > 0);
		Assert.isTrue(timeToIdleSeconds == 0 || delta < timeToIdleSeconds);
		Assert.isTrue(timeToLiveSeconds == 0 || delta < timeToLiveSeconds);
		if (timeToIdleSeconds == 0 && timeToLiveSeconds == 0) {
			put(key, value, 0, 0);
		} else {
			int random = ThreadLocalRandom.current().nextInt(-delta, delta);
			put(key, value,
					timeToIdleSeconds == 0 ? 0 : timeToIdleSeconds + random,
					timeToLiveSeconds == 0 ? 0 : timeToLiveSeconds + random);
		}
	}

	@Override
	public void put(Object key, Object value) {
		put(new Element(key, value));
	}

	@Override
	public void put(Object key, Object value, int timeToIdleSeconds, int timeToLiveSeconds) {
		put(new Element(key, value, timeToIdleSeconds, timeToLiveSeconds));
	}

	@Override
	public void put(String cacheName, Object key, Object value) {
		put(cacheName, new Element(key, value));
	}

	private void put(Element element) {
		put(EhcacheConstant.ALL_CACHE, element);
	}

	private void put(String cacheName, Element element) {
		Cache cache = ehcacheManager.getCache(cacheName);
		cache.put(element);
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
	public void remove(Object key) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		cache.remove(key);
	}
	
	@Override
	public void removeBatch(List<Object> keys) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		cache.removeAll(keys);
	}

	@Override
	public Object get(String cacheName, Object key) {
		Cache cache = ehcacheManager.getCache(cacheName);
		Element e = cache.get(key);
		if (e == null) {
			return null;
		}
		return e.getObjectValue();
	}

	@Override
	public void remove(String cacheName, Object key) {
		Cache cache = ehcacheManager.getCache(cacheName);
		cache.remove(key);
	}
	
}
