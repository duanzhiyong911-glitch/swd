package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.general.entity.po.LoginLog;
import com.swd.ljdw.general.entity.po.SysLog;

import java.util.List;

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
	void insert(LoginLog loginLog);
	
	/**
	 * 查找分页数据
	 * @param type
	 * @param id
	 * @param startTime
	 * @param endTime
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	IPage<LoginLog> queryPage(Integer type,Long id,String startTime,String endTime,Integer rowCount,Integer pageNO);


	IPage<SysLog> queryPage(Page<LoginLog> page, SysLogReqDto logReq, TokenUser user);

    void clearInvalid();

	List<LoginLog> queryByLoginTime(String loginTime);

}