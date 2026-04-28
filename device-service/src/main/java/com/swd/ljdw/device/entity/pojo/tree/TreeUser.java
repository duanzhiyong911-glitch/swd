package com.swd.ljdw.device.entity.pojo.tree;

import lombok.Data;
import lombok.ToString;

/**
 * 前段获取用户树
 * @author Leon 
 * 2017年9月8日 下午2:30:09
 */
@Data
@ToString
public class TreeUser implements Comparable<TreeUser>{
	/** 用户id */
	private Long userId;
	/** 父id */
	private Long parentId;
	/** 用户类型 */
	private Integer userType;
	/** 用户显示名称 */
	private String name;
	/** 是否有子用户 */
	private Boolean hasChild = true;
	/** 直属数量 */
	private Integer underNum = 0;
	/** 所有数量 */
	private Integer totalNum = 0;
	/** 用户账号 */
	private String userName;
	public TreeUser() {
		super();
	}

	public TreeUser(Long userId, Long parentId, Integer userType, String name) {
		super();
		this.userId = userId;
		this.parentId = parentId;
		this.userType = userType;
		this.name = name;
	}

	public TreeUser(Long userId, Long parentId, Integer userType, String name, String userName) {
		this.userId = userId;
		this.parentId = parentId;
		this.userType = userType;
		this.name = name;
		this.userName = userName;
	}

	public TreeUser(Long userId, Long parentId, Integer underNum, Integer totalNum) {
		super();
		this.userId = userId;
		this.parentId = parentId;
		this.underNum = underNum;
		this.totalNum = totalNum;
	}

	@Override
	public int compareTo(TreeUser tu) {
		return this.getName().compareTo(tu.getName());
	}
	

}
