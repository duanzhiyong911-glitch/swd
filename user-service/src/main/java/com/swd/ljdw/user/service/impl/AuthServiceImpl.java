package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.UserPermission;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.AuthService;
import com.swd.ljdw.user.service.UserPermissionService;
import com.swd.ljdw.user.service.UserService;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service("authService")  
public class AuthServiceImpl implements AuthService {  
	@Autowired 
    private TreeRestructionService treeService;
	@Autowired 
	private UserPermissionService userPermissionService;

	@Autowired
	@Lazy
	private UserService userService;

	@Value("${enoon.specific.userId:#{null}}")
	private String specificUserId;

	@Override
	public void authUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId){
		if (userId.equals(targetUserId)) {
			return;
		}
		if (userType.equals(UserConstant.ACCOUNT_CAR)) {
			if (!userId.equals(targetUserId)) {
				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
			}
		} //定制客户暂不做校验，userType为10
		else if(UserConstant.ACCOUNT_CUSTOMIZED_USER.equals(userType)) {
			return;
		}else {
			if (targetUserType.equals(UserConstant.ACCOUNT_CAR)) {
				treeService.nodeAuthCheck(userId, targetUserId);
			} else {
				treeService.groupAuthCheck(userId, targetUserId);
			}
		}
	}

//	@Override
//	public void authUserOperaCarSpecific(User user, Car carDB) {
//		if(specificUserId==null){
//			return;
//		}
//		if(specificUserId.equals(carDB.getUserId())){
//			return;
//		}
//		if(user.getUserType()==UserConstant.ACCOUNT_CAR){
//			Integer count = userService.getSpecificUser(carDB.getUserId(), specificUserId);
//            if(count==null|| count > 0){
//				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//			}
//		}
//	}

	@Override
	public void authUserPermission(Long userId, Integer userPermissionType) {
		UserPermission userPermission=userPermissionService.getByUserIdAndUserPermissionType(userId, userPermissionType);
		
		if(userPermission!=null&&!userPermission.getIsOpen()){
			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
		}
		
	}

	@Override
	public Boolean AuthUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId) {
		if (userId.equals(targetUserId)) {
			return Boolean.TRUE;
		}
		//定制客户暂不做校验，userType为10
		if(UserConstant.ACCOUNT_CUSTOMIZED_USER.equals(userType)) {
			return Boolean.TRUE;
		}
		if (userType.equals(UserConstant.ACCOUNT_CAR)) {
			return Boolean.FALSE;
		} else {
			if (targetUserType.equals(UserConstant.ACCOUNT_CAR)) {
				return treeService.NodeAuthCheck(userId, targetUserId);
			} else {
				return treeService.GroupAuthCheck(userId, targetUserId);
			}
		}
	}

	@Override
	public void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId) {
		if (UserConstant.ADMIN_PARENT_ID.equals(parentId)) {
			return;
		}
			//定制客户暂不做校验，userType为10
		if(UserConstant.ACCOUNT_CUSTOMIZED_USER.equals(userType)) {
			return ;
		}
		if(UserConstant.ACCOUNT_CAR.equals(userType)){
			if(!userId.equals(targetUserId)){
				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
			}
			return;
		}
		//校验对车辆的权限
		if(UserConstant.ACCOUNT_CAR.equals(targetUserType)){
			treeService.nodeAuthCheck(userId, targetUserId);
			return;
		}
		//校验对用户的权限
		if(!userId.equals(targetUserId)) {
			treeService.groupAuthCheck(userId, targetUserId);
		}
	}

    @Override
    public void checkDeviceAuth(TokenUser tokenUser, Long carId) {
		if (!userService.checkDeviceAuth(tokenUser, carId)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
    }

    @Override
    public void checkEntAuth(TokenUser user, Long entId) {
		if (!userService.checkEntAuth(user, entId)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
    }
}  
