package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.function.pack.RemoteFunctionVo;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.Map;

/**
 * 账户service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface SassFunctionFeignService {

		/**
	 * 根据车辆id查找
	 * @param tokenUser
	 * @return
	 */
	Map<String, RemoteFunctionVo> getAvailableFuncByLoginFeign(TokenUser tokenUser);

}