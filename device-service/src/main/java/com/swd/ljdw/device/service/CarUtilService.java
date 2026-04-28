package com.swd.ljdw.device.service;

import java.util.List;
import java.util.Map;

/**
 * 车辆工具service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarUtilService {  
	/**
	 * 根据carId查询imei
	 * @param carId
	 * @return
	 */
	String getImeiByCarId(Long carId);

	/**
	 * 根据carId集合查询imei集合
	 * @param carIds
	 * @return
	 */
	Map<Long, String> getImeisByCarIds(List<Long> carIds);

	/**
	 * 根据deviceId查询imei
	 * @param deviceId 设备Id
	 * @return imei
	 */
	String getImeiByDeviceId(Long deviceId);
}