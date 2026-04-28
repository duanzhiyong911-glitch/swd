package com.swd.ljdw.commons.pojo;

import lombok.Data;

/**
 * 登录日志
 * @author Leon
 * 2017年4月26日 下午7:28:29
 */
@Data
public class LoginLogMsg {
	/** fkId类型 */
	private Integer fkIdType;

	private Long fkId;

	private Long entId;
	/**登录时间*/
	private String loginTime;
	/**ip*/
	private String ip;
	/**代理*/
	private String agent;
}
