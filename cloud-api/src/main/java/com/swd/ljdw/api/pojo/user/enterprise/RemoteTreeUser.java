package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 前段获取用户树
 * @author Leon 
 * 2017年9月8日 下午2:30:09
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteTreeUser implements Comparable<RemoteTreeUser>{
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

	@Override
	public int compareTo(RemoteTreeUser tu) {
		return this.getName().compareTo(tu.getName());
	}
	

}
