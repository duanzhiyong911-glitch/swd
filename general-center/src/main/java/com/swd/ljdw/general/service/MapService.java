package com.swd.ljdw.general.service;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.entity.pojo.AddressVO;

import java.util.List;
import java.util.Map;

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

	/**
	 * 批量获取地址描述
	 * @param pointDtoList
	 * @return
	 */
	List<String> getAddress(List<JSONObject> pointDtoList);

	/**
	 * 批量解析地址，用于报表导出
	 * key: 经度-纬度 value：地址
	 */
	Map<String, String> parseAddressBatch(List<AddressVO> addressVOList, Long entId, String lang);

	/**
	 * 地址缓存库批量获取地址
	 * key：经度-纬度 value：地址
	 */
	Map<String, String> getAddressCacheBatch(List<AddressVO> addressVOList);

}  