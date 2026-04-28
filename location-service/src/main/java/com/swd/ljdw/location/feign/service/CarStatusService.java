package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.location.feign.dto.CarStatusDto;

import java.util.List;

/**
 * 车辆状态service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarStatusService {

	/**
	 * 根据carId批量获取
	 * @param targetCarIds
	 * @param mapType
	 * @return
	 */
	List<CarStatusDto> getStatusByCarIds(List<Long> targetCarIds, Integer mapType);



}