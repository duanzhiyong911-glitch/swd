package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.LoginLogMsg;

/**
 * 登录日志service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface LoginLogService {  
	/**
	 * 添加
	 * @param loginLog
	 */
	void insert(LoginLogMsg loginLog);
	
}  