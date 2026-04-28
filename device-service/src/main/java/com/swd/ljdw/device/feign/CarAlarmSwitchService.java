package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;

import java.util.List;

/**
 * 车辆告警开关service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarAlarmSwitchService {

	/**
	 * 根据车辆id查询
	 * @param carId
	 * @return
	 */
	List<CarAlarmSwitchDto> getByCarId(Long carId);

	/**
	 * 根据车辆id和类型查询
	 * @param carId
	 * @param type
	 * @return
	 */
	CarAlarmSwitchDto getByCarIdAndType(Long carId, Integer type);

	/**
	 * 批量查询
	 * @param carIds
	 * @param type
	 * @return
	 */
	List<CarAlarmSwitchDto> getByTypeAndCarIds(List<Long> carIds, Integer type);
	
	void edit(CarAlarmSwitchDto carAlarmSwitch);

	void editBatch(Long carId, List<CarAlarmSwitchDto> carAlarmSwitches);

	/**
	 * 维护用-批量修改设备的开关
	 * @author: saiuna
	 * @Date: 2021/1/28  10:56
	 */
    void editBatchByCarIds(List<Long> carIds, List<CarAlarmSwitchDto> switches);
	
	boolean checkValueIsTimeList(String value, String lang);

    List<CarAlarmSwitchDto> getByCarIdV2(Long carId);
}