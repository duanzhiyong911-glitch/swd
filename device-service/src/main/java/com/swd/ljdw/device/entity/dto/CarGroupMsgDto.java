package com.swd.ljdw.device.entity.dto;

import lombok.Data;
import org.apache.ibatis.annotations.Param;

/**
 * 添加组字段
 * @author gsb
 *
 */
@Data
public class CarGroupMsgDto {
	
	/** 用户id */
	private Long userId;
	/** 分组名称 */
	private String name;
	private Integer sort;

	private Integer objectType;
	private Long objectId;
	private Long deptId;

	@Override
	public String toString() {
		return "CarGroupMsgDto [userId=" + userId + ", name=" + name + "]";
	}
	
	

}
