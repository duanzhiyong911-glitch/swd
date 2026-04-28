package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("tokenService")
public class TokenServiceImpl implements TokenService {
	@Autowired  
    private RedisService redisService;

	@Override
	public void clearTokenV1(String redisPrefix, Long id) {
		redisService.del(redisPrefix+id);
	}

}  