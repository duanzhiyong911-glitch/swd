package com.swd.ljdw.location.consumer.service;

import com.swd.ljdw.location.constant.consumer.EhcacheConstant;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.po.PhonePosition;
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

@Service("ehcacheService")  
@Slf4j
public class EhcacheServiceImpl implements EhcacheService{
	@Resource
	@Qualifier("netCacheManager")
	private CacheManager ehcacheManager;
	
	@Override
	public void put(Object key, Object value) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		cache.put(new Element(key, value));
	}

	@Override
	public void put(String cacheName, Object key, Object value) {
		Cache cache = ehcacheManager.getCache(cacheName);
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
	public void remove(Object key) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		cache.remove(key);
	}

	
	@Override
	public Boolean getLock(String key, Long seconds) {
		Cache lockCache = ehcacheManager.getCache(EhcacheConstant.LOCK_CACHE);
		Long curVal = System.currentTimeMillis();
		Element e = lockCache.putIfAbsent(new Element(key, curVal));
		if (null == e) {
			return true;
		}
		Long preVal = (Long)e.getObjectValue();
	    if((curVal-preVal)/1000>=seconds) {
	    	releaseLock(key);
	    	log.warn(key+"超时释放锁");
	    }
		return false;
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
	public void addPositionCache(String imei, GwPosition position) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		String key = "list."+imei;
		boolean keyLock = true;
		try {
			keyLock = cache.tryWriteLockOnKey(key, 100);
			if(!keyLock) {
				log.warn("imei={}未获得并发锁，丢弃数据={}", imei, position);
				return;
			}
			List<GwPosition> posList = new LinkedList<>();
			posList.add(position);
			Element element = cache.putIfAbsent(new Element(key, posList));
			if(element==null) {
				return;
			}
			posList = (LinkedList<GwPosition>)cache.get(key).getObjectValue();
			posList.add(position);
			cache.put(new Element(key, posList));
		} catch (Exception e) {
			log.error("addPositionCache异常={}", e);
		}finally {
			if(keyLock) {
				try {
					cache.releaseWriteLockOnKey(key);
				} catch (Exception e2) {
					//获取锁异常，尝试释放锁
					log.error("addPositionCache释放锁异常={}", e2);
				}
			}
		}
		
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<GwPosition> getAllPositionCache(String imei) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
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
			List<GwPosition> posList = ((LinkedList<GwPosition>)element.getObjectValue());
			return posList;
		} catch (InterruptedException e) {
			log.error("getAllPositionCache获取锁异常={}", e);
			return null;
		}finally {
			if(keyLock) {
				try {
					cache.releaseWriteLockOnKey(key);
				} catch (Exception e2) {
					log.error("getAllPositionCache释放锁异常={}", e2);
				}
			}
		}
	}
	
	@Override
	public void releaseLock(String key) {
		Cache lockCache = ehcacheManager.getCache(EhcacheConstant.LOCK_CACHE);
		lockCache.remove(key);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void addPhonePositionCache(String imei, PhonePosition position) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		String key = "phone:position:list:" + imei;
		boolean keyLock = true;
		try {
			keyLock = cache.tryWriteLockOnKey(key, 100);
			if (!keyLock) {
				log.warn("imei={}未获得并发锁，丢弃数据={}", imei, position);
				return;
			}
			List<PhonePosition> posList = new LinkedList<>();
			posList.add(position);
			Element element = cache.putIfAbsent(new Element(key, posList));
			if (element == null) {
				return;
			}
			posList = (LinkedList<PhonePosition>) cache.get(key).getObjectValue();
			posList.add(position);
			cache.put(new Element(key, posList));
		} catch (Exception e) {
			log.error("addPositionCache异常={}", e);
		} finally {
			if (keyLock) {
				try {
					cache.releaseWriteLockOnKey(key);
				} catch (Exception e2) {
					//获取锁异常，尝试释放锁
					log.error("addPositionCache释放锁异常={}", e2);
				}
			}
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<PhonePosition> getAllPhonePositionCache(String imei) {
		Cache cache = ehcacheManager.getCache(EhcacheConstant.ALL_CACHE);
		String key = "phone:position:list:" + imei;
		boolean keyLock = true;
		try {
			keyLock = cache.tryWriteLockOnKey(key, 100);
			if (!keyLock) {
				log.warn("getAllPositionCache未获得锁，imei={}", imei);
				return null;
			}
			Element element = cache.removeAndReturnElement(key);
			if (element == null) {
				return null;
			}
			List<PhonePosition> posList = ((LinkedList<PhonePosition>) element.getObjectValue());
			return posList;
		} catch (InterruptedException e) {
			log.error("getAllPositionCache获取锁异常={}", e);
			return null;
		} finally {
			if (keyLock) {
				try {
					cache.releaseWriteLockOnKey(key);
				} catch (Exception e2) {
					log.error("getAllPositionCache释放锁异常={}", e2);
				}
			}
		}
	}

}
