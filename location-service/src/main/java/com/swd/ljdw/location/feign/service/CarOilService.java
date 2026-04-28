package com.swd.ljdw.location.feign.service;


import com.swd.ljdw.location.feign.dto.CarOilDto;

/**
 * 油量service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarOilService {

	/**
	 * 根据id查询
	 * @param carId
	 * @return
	 */
	CarOilDto getByCarId(Long carId);

	
}  