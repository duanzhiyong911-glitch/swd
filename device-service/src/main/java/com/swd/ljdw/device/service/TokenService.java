package com.swd.ljdw.device.service;

/**
 * token service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface TokenService {

	void clearTokenV1(String redisToken, Long id);

}