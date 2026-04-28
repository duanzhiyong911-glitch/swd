package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.multimedia.constant.EhcacheConstant;
import com.swd.ljdw.multimedia.service.EhcacheService;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author admin
 */
@Service("ehcacheService")
public class EhcacheServiceImpl implements EhcacheService {

	@Resource
	@Qualifier("netCacheManager")
	private CacheManager ehcacheManager;
	
	@Override
	public void put(Object key, Object value) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		cache.put(new Element(key, value));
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

}
