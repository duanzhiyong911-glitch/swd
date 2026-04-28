package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.mapper.core.UserPermissionTypeDao;
import com.swd.ljdw.user.entity.pojo.UserPermissionType;
import com.swd.ljdw.user.service.UserPermissionTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("userPermissionTypeService")  
public class UserPermissionTypeServiceImpl implements UserPermissionTypeService {  
	@Autowired 
    private UserPermissionTypeDao userPermissionTypeDao;

	@Override
	public List<UserPermissionType> getAll() {
		return userPermissionTypeDao.getAll();
	}


	

}  