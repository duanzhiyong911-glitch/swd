package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.user.mapper.core.UserPermissionDao;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.entity.pojo.UserPermission;
import com.swd.ljdw.user.service.AuthService;
import com.swd.ljdw.user.service.UserPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("userPermissionService")  
public class UserPermissionServiceImpl implements UserPermissionService {  
	@Autowired 
    private UserPermissionDao userPermissionDao;
	@Autowired
	@Lazy
	private AuthService authService;

	@Override
	public void insert(UserPermission userPermission) {
		userPermissionDao.insert(userPermission);
	}

	@Override
	public List<UserPermission> getByUserId(Long userId) {
		return userPermissionDao.getByUserId(userId);
	}

	@Override
	public UserPermission getByUserIdAndUserPermissionType(Long userId, Integer userPermissionType) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("userId", userId);
		params.put("userPermissionType", userPermissionType);
		
		return userPermissionDao.getByUserIdAndUserPermissionType(params);
	}

	@Override
	public void update(UserPermission userPermission) {
		userPermissionDao.update(userPermission);
	}

	@Override
	@Transactional
	public void setPermission(Integer userType,Long userId,Long targetUserId, List<Integer> openUserPermissionTypeIds, List<Integer> closeUserPermissionTypeIds) {
		/**权限判断*/
		/**无法修改自己的权限*/
		if(userId.equals(targetUserId)){
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		/**是否对目标用户有修改的权限*/
		authService.authUserOperaCar(userType, userId, UserConstant.ACCOUNT_AGENT, targetUserId);
		
		
		/**更新需要打开的开关*/
		for(Integer userPermissionTypeId:openUserPermissionTypeIds){
			/**查询是否存在*/
			UserPermission userPermisssionDB=getByUserIdAndUserPermissionType(targetUserId,userPermissionTypeId);
			if(userPermisssionDB==null){
				insert(new UserPermission(targetUserId,userPermissionTypeId,true));
			}else{
				update(new UserPermission(targetUserId,userPermissionTypeId,true));
			}
		}
		
		/**更新需要关闭的开关*/
		for(Integer userPermissionTypeId:closeUserPermissionTypeIds){
			/**查询是否存在*/
			UserPermission userPermisssionDB=getByUserIdAndUserPermissionType(targetUserId,userPermissionTypeId);
			if(userPermisssionDB==null){
				insert(new UserPermission(targetUserId,userPermissionTypeId,false));
			}else{
				update(new UserPermission(targetUserId,userPermissionTypeId,false));
			}
		}
	}

}  