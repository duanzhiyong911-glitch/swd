package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.entity.po.UserRole;
import com.swd.ljdw.user.mapper.core.UserRoleDao;
import com.swd.ljdw.user.service.UserRoleService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zcone
 */
@Service
public class UserRoleServiceImpl implements UserRoleService {
	
	@Resource
	private UserRoleDao userRoleDao;

	@Override
	public void insert(UserRole userRole) {
		userRoleDao.insert(userRole);
	}

	@Override
	public void saveBatch(List<UserRole> userRoleList) {
		userRoleDao.insertBatch(userRoleList);
	}

	@Override
	public void deleteByUserId(Long userId) {
		userRoleDao.deleteByUserId(userId);
	}
	@Override
	public List<UserRole> listByRoleIds(List<Long> roleIdList, Long entId){
		return userRoleDao.listByRoleIds(roleIdList, entId);
	}


	@Override
	public List<UserRole> getByUserId(Long userId) {
		return userRoleDao.getByUserId(userId);
	}

	@Override
	public List<UserRole> getByRoleId(Long roleId) {
		return userRoleDao.getByRoleId(roleId);
	}

	@Override
	public Long getRoleId(Long userId) {
		return userRoleDao.getRoleId(userId);
	}

	@Override
	public List<UserRole> getByUserIdList(String userIdList) {
		return userRoleDao.getByUserIdList(userIdList);
	}

    @Override
    public void update(Long roleId, Long employeeId) {
        userRoleDao.update(roleId, employeeId);
    }

}
