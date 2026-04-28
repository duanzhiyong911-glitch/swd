package com.swd.ljdw.user.entity.pojo;

/**
 * 用户权限
 * @author Leon 
 * 2017年10月21日 下午3:16:20
 */
public class UserPermission {
	/** 用户id */
	private Long userId;
	/** 用户权限类型id */
	private Integer userPermissionType;
	/** 是否打开 */
	private Boolean isOpen;
	
	public UserPermission() {
		super();
	}
	
	public UserPermission(Long userId, Integer userPermissionType, Boolean isOpen) {
		super();
		this.userId = userId;
		this.userPermissionType = userPermissionType;
		this.isOpen = isOpen;
	}



	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getUserPermissionType() {
		return userPermissionType;
	}

	public void setUserPermissionType(Integer userPermissionType) {
		this.userPermissionType = userPermissionType;
	}

	public Boolean getIsOpen() {
		return isOpen;
	}

	public void setIsOpen(Boolean isOpen) {
		this.isOpen = isOpen;
	}

	@Override
	public String toString() {
		return "UserPermission [userId=" + userId + ", userPermissionType=" + userPermissionType + ", isOpen=" + isOpen + "]";
	}

}
