package com.swd.ljdw.multimedia.service;


/**
 * @author admin
 */
public interface EhcacheService {

	void put(Object key, Object value);

	Object get(Object key);
}
