package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.location.feign.dto.CarAlarmSwitchDto;

/**
 * 车辆告警开关service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarAlarmSwitchService {

	/**
	 * 根据车辆id和类型查询
	 * @param carId
	 * @param type
	 * @return
	 */
	CarAlarmSwitchDto getByCarIdAndType(Long carId, Integer type);

}