package com.swd.ljdw.user.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * App推送
 * @author Leon 
 * 2017年8月19日 下午4:48:08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppPush {
	/** 用户类型 */
	private Integer type;
	/** 用户id */
	private Long id;
	/** 客户端类型（1：安卓；2：苹果） */
	private Integer clientType;
	/** 客户端id */
	private String clientId;
	/** 更新时间 */
	private Long updateTime;
	/** 客户端语言 */
	private String lang;

}
