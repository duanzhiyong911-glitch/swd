package com.swd.ljdw.user.entity.pojo;

import lombok.Data;
import lombok.ToString;

/**
 * 用户头像
 * @author Leon 
 * 2018年4月28日 上午11:09:08
 */
@Data
@ToString
public class UserImage {
	/** 用户类型 */
	private Integer fkIdType;
	/** 用户id */
	private Long fkId;
	/** 最后更新时间 */
	private Long updateTime;
	/** 头像id */
	private String imageId;

}
