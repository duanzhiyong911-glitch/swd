package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.User;

/**
 * token service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface TokenService {  
	/**
	 * 设置用户
	 * @param user
	 */
	void setUser(String token,User user);

	void setUserV2(String token, TokenUser user);

	/**
	 * 设置分享用户
	 * 	暂时只支持用户分享
	 * */
	void setSharedUser(String token, User user, Integer expired);

	/**
	 * 获取用户
	 * @param token
	 * @return
	 */
	User getUser(String token);

	User getSharedUser(String token);

	boolean getIsExistUser(String token);
	
	/**
	 * 清除token信息
	 * @param userId
	 */
	void clearToken(Integer userType,Long userId);

	/**
	 * 清除token信息
	 */
	void clearToken(String token);

	void clearTokenV1(String redisToken, Long id);

	/**
	 * 免登录
	 */
    void setUser(String token, User user, boolean autoLogin);
}