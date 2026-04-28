package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;

/**
 * 权限校验service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface AuthService {  
	/**
	 * 校验用户是否有操作车辆的权限
	 * @param userType
	 * @param userId
	 * @param carId
	 */
	void authUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId);

	void checkDeviceAuth(TokenUser tokenUser, Long carId);
	
	void checkDeviceAuth(TokenUser tokenUser, List<Long> carIds);
	
	List<Long> filterUserAuth(TokenUser user, List<Long> carIds);
}