package com.swd.ljdw.user.entity.pojo;

/**
 * 用户权限类型
 * @author Leon 
 * 2017年10月21日 下午2:54:21
 */
public class UserPermissionType {
	/** 用户权限id */
	private Integer userPermissionTypeId;
	/** 用户权限名称 */
	private String name;

	public Integer getUserPermissionTypeId() {
		return userPermissionTypeId;
	}

	public void setUserPermissionTypeId(Integer userPermissionTypeId) {
		this.userPermissionTypeId = userPermissionTypeId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return "UserPermissionType [userPermissionTypeId=" + userPermissionTypeId + ", name=" + name + "]";
	}

}
