package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;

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
	@Deprecated
	void authUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId);

	/**
	 * 校验用户是否有操作车辆的权限  有返回值
	 * @param userType
	 * @param userId
	 * @param targetUserType
	 * @param targetUserId
	 * @return
	 */
	@Deprecated
	Boolean AuthUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId);

	/***
	 * 校验用户是否有操作车辆的权限
	 * @param userType
	 * @param userId
	 * @param targetUserType
	 * @param targetUserId 目标编号， 不可为null
	 * @param parentId 父级编号，为-1 时不做权限处理
	 * @throws throw Exception if no author
	 */
	@Deprecated
	void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId);

    void checkDeviceAuth(TokenUser tokenUser, Long carId);

	Boolean checkDeviceAuth(Long entId, Long carId);

	void checkEntAuth(TokenUser tokenUser, Long entId);

	Boolean checkEntAuth(Long entId, Long targetEntId);
}