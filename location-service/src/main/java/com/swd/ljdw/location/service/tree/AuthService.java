package com.swd.ljdw.location.service.tree;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.location.service.tree.TreeRestructionService;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;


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


	
	/**
	 * 校验用户是否有操作车辆的权限  有返回值
	 * @param userType
	 * @param userId
	 * @param carId
	 * @return
	 */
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
	void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, @NonNull Long targetUserId, Long parentId);

    void checkDeviceAuth(TokenUser userDto, Long carId);
}