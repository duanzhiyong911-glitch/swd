package com.swd.ljdw.general.entity.api.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

/**
 * 虚拟账号
 * @author Leon 
 * 2019年2月19日 下午7:23:57
 */
@Slf4j
@Data
@ApiModel(description = "虚拟账号")
public class UserFic implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "虚拟用户id")
	private Integer userFicId;

	@ApiModelProperty(value = "管理用户id")
	private Long userId;

	@ApiModelProperty(value = "登录名称")
	private String name;

	@ApiModelProperty(value = "密码")
	private String password;

	@ApiModelProperty(value = "添加时间")
	private String addTime;

	@ApiModelProperty(value = "功能")
	private String functions;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "是否可用")
	private Boolean available;

	@ApiModelProperty(value = "邮箱")
	private String email;

	@ApiModelProperty(value = "客户姓名")
	private String userName;

	@ApiModelProperty(value = "角色编号")
	private List<Long> roleIds;

	@ApiModelProperty(value = "角色名称")
	private String roleName;

	@ApiModelProperty(value = "电话号码")
	private String mobile;

	@ApiModelProperty(value = "角色id")
	private Long roleId;
	@ApiModelProperty(value = "角色标识")
	private String perm;
	@ApiModelProperty(value = "token")
	private String token;
	@ApiModelProperty(value = "是否默认分配角色")
	private Integer isDefaultAssigned;

	public Integer getUserFicId() {
		return userFicId;
	}

	public void setUserFicId(Integer userFicId) {
		this.userFicId = userFicId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getAddTime() {
		return addTime;
	}

	public void setAddTime(String addTime) {
		this.addTime = addTime;
	}

	public String getFunctions() {
		return functions;
	}

	public void setFunctions(String functions) {
		this.functions = functions;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Boolean getAvailable() {
		return available;
	}

	public void setAvailable(Boolean available) {
		this.available = available;
	}

	public List<Long> getRoleIds() {
		return roleIds;
	}

	public void setRoleIds(List<Long> roleIds) {
		this.roleIds = roleIds;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	@Override
	public String toString() {
		return "UserFic{" +
				"userFicId=" + userFicId +
				", userId=" + userId +
				", name='" + name + '\'' +
				", password='" + password + '\'' +
				", addTime='" + addTime + '\'' +
				", functions='" + functions + '\'' +
				", remark='" + remark + '\'' +
				", available=" + available +
				", roleIds=" + roleIds +
				", roleName='" + roleName + '\'' +
				", mobile='" + mobile + '\'' +
				'}';
	}
}
