package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.User;

/**
 * token service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface ToClientTokenService {

	/**
	 * 设置C端用户
	 * @param token token
	 * @param user C端用户
	 */
	void setToClientUser(String token, ToClientUser user);

	/**
	 * 设置分享用户
	 * 	暂时只支持用户分享
	 * */
	void setSharedUser(String token, User user, Integer expired);

	/**
	 * 获取C端用户
	 * @param token token
	 * @return ToClientUser
	 */
	ToClientUser getToClientUser(String token);

	/**
	 * 获取C端用户
	 * @param userId 用户id
	 * @return ToClientUser
	 */
	ToClientUser getToClientUser(Long userId);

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

	/**
	 * 清除token信息
	 */
	void clearToken(ToClientUser tokenUser);


	void clearTokenV1(String redisToken, Long id);

}