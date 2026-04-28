package com.swd.ljdw.commons.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 虚拟账号
 * @author Leon 
 * 2019年2月19日 下午7:23:57
 */
@Data
@ToString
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

}
