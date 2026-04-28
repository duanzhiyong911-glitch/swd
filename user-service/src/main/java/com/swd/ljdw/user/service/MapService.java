package com.swd.ljdw.user.service;
  
/**
 * 地址解析service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface MapService {  
	/**
	 * 获取地址描述
	 * @param lon
	 * @param lat
	 * @return
	 */
	String getAddress(Double lon,Double lat);
	
}  