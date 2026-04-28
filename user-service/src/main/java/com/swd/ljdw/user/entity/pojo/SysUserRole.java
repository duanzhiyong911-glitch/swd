package com.swd.ljdw.user.entity.pojo;

import java.io.Serializable;

/**
 * 用户与角色对应关系 实体
 * @author: saiuna
 * @Date: 2020/9/2  14:21
 */
public class SysUserRole implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;

	/**
	 * 用户ID
	 */
	private Long userId;

	/**
	 * 角色ID
	 */
	private Long roleId;

	/**
	 * 用户类型
	 */
	private Integer userType;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getRoleId() {
		return roleId;
	}

	public void setRoleId(Long roleId) {
		this.roleId = roleId;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	@Override
	public String toString() {
		return "SysUserRole{" +
				"id=" + id +
				", userId=" + userId +
				", roleId=" + roleId +
				", userType=" + userType +
				'}';
	}
}