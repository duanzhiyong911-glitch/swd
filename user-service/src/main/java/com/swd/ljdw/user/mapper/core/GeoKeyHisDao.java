package com.swd.ljdw.user.mapper.core;


import java.util.Map;

/**
 * Key历史数据备份
 * @author xuejun
 * 2019年4月4日
 */
public interface GeoKeyHisDao {
	/**
	 * 新增数据备份
	 */
	void insertSelected(Map<String,Object> params);
	
	/**
	 * 删除过期的数据
	 */
	void deleteExpired(String createTime);
}