package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.service.AuthService;
import com.swd.ljdw.general.service.TreeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service("authService")  
public class AuthServiceImpl implements AuthService {
	@Autowired 
    private TreeService treeService;

	@Autowired
	private RemoteUserService remoteUserService;

//	@Override
//	public void authUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId){
//		if (userId.equals(targetUserId)) {
//			return;
//		}
//		if(userType== UserConstant.ACCOUNT_CAR){
//			if(!userId.equals(targetUserId)){
//				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//			}
//		}else{
//			if(targetUserType==UserConstant.ACCOUNT_CAR){
//				treeService.nodeAuthCheck(userId, targetUserId);
//			}else{
//				treeService.groupAuthCheck(userId, targetUserId);
//			}
//		}
//	}

	@Override
	public Boolean checkEntAuth(TokenUser user, Long entId) {
		JsonResult<Boolean> jsonResult = remoteUserService.checkEntAuth(user, entId);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(Boolean.FALSE);
	}

	@Override
	public Boolean checkDeviceAuth(TokenUser user, Long carId) {
		JsonResult<Boolean> jsonResult = remoteUserService.checkDeviceAuth(user, carId);
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(Boolean.FALSE);
	}
    
    @Override
    public Boolean checkDeviceAuth(RemoteEnterprise enterprise, CarDto car) {
		JsonResult<Boolean> jsonResult = remoteUserService.checkDeviceAuth(enterprise, car.getEntId());
		return Optional.ofNullable(jsonResult)
				.map(JsonResult::getData)
				.orElse(Boolean.FALSE);
    }
    //
	// @Override
	// public void authUserOperaCarSpecific(User user, Car carDB) {
	// 	if(specificUserId==null){
	// 		return;
	// 	}
	// 	if(specificUserId.equals(carDB.getUserId())){
	// 		return;
	// 	}
	// 	if(user.getUserType()==UserConstant.ACCOUNT_CAR){
	// 		Integer count = userService.getSpecificUser(carDB.getUserId(), specificUserId);
    //         if(count==null|| count > 0){
	// 			throw new BaseException(EErrorType.NO_AUTHOR);
	// 		}
	// 	}
	// }
	//
	// @Override
	// public void authUserPermission(Long userId, Integer userPermissionType) {
	// 	UserPermission userPermission=userPermissionService.getByUserIdAndUserPermissionType(userId, userPermissionType);
	//
	// 	if(userPermission!=null&&!userPermission.getIsOpen()){
	// 		throw new BaseException(EErrorType.NO_AUTHOR);
	// 	}
	//
	// }
	//
	// @Override
	// public Boolean AuthUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId) {
	// 	if (userId.equals(targetUserId)) {
	// 		return Boolean.TRUE;
	// 	}
	// 	if(userType==UserConstant.ACCOUNT_CAR){
	// 		if(!userId.equals(targetUserId)){
	// 			return Boolean.FALSE;
	// 		}
	// 	}else{
	// 		if(targetUserType==UserConstant.ACCOUNT_CAR){
	// 			return treeService.NodeAuthCheck(userId, targetUserId);
	// 		}else{
	// 			return treeService.GroupAuthCheck(userId, targetUserId);
	// 		}
	// 	}
	// 	return Boolean.FALSE;
	// }
	//
	// @Override
	// public void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId) {
	// 	if (UserConstant.ADMIN_PARENT_ID.equals(parentId)) {
	// 		return;
	// 	}
	//
	// 	if(UserConstant.ACCOUNT_CAR.equals(userType)){
	// 		if(!userId.equals(targetUserId)){
	// 			throw new BaseException(EErrorType.NO_AUTHOR);
	// 		}
	// 		return;
	// 	}
	// 	//校验对车辆的权限
	// 	if(UserConstant.ACCOUNT_CAR.equals(targetUserType)){
	// 		treeService.nodeAuthCheck(userId, targetUserId);
	// 		return;
	// 	}
	// 	//校验对用户的权限
	// 	if(!userId.equals(targetUserId)) {
	// 		treeService.groupAuthCheck(userId, targetUserId);
	// 	}
	// }

}  
