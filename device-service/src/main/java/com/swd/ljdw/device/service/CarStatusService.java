package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarDiagnosisResDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;

import java.util.List;
import java.util.Map;

/**
 * 车辆状态service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarStatusService {
	/**
	 * 获取车辆分组结构和最后状态
	 * @param userType 用户类型
	 * @param userId 用户id
	 * @param targetCarIds 目标设备id
	 * @param mapType 地图类型
	 * @return List<CarStatusDto>
	 */
	List<CarStatusDto> getCarStatus(TokenUser tokenUser, List<Long> targetCarIds, Integer mapType);
	
	/**
	 * 根据用户id查询
	 * @param userId
	 * @param targerUserId
	 * @param mapType
	 * @return
	 */
	@Deprecated
//	List<CarStatusDto> getByObjectType(Integer userType, Long userId, Long targerUserId, Integer mapType);
	
	/**
	 * 根据carId批量获取
	 *
	 * @param targetCarIds
	 * @param mapType
	 * @return
	 */
	List<CarStatusDto> getStatusByCarIds(List<Long> targetCarIds, Integer mapType);

	/**
	 * 根据carId批量获取
	 *
	 * @param targetCarIds
	 * @param mapType
	 * @return
	 */
	List<CarStatusDto> getCarStatusByCarIds(List<Long> targetCarIds, Integer mapType);

	/**
	 * 根据carId批量获取
	 *
	 * @param targetCarIds
	 * @param mapType
	 * @return
	 */
	Map<Long,CarStatusDto> getStatusMapByCarIds(List<Long> targetCarIds, Integer mapType);

	/**
	 * 根据carId批量获取
	 * @param targetCarIds 目标设备Id
	 * @param mapType 地图类型
	 * @return List<CarStatusDto>
	 */
	List<CarStatusDto> getStatusByDeviceIds(List<Long> targetCarIds,Integer mapType);

	/**
	 * 根据 carIdImeiMap 批量获取
	 * @param carIdImeiMap
	 * @param mapType
	 * @return
	 */
	List<CarStatusDto> getStatusByMap(Map<Long, String> carIdImeiMap, Integer mapType);

	/**
	 * 根据分组id查询最后状态
	 *
	 * @param targerUserId
	 * @param groupId
	 * @param mapType
	 * @return
	 */
	List<CarStatusDto> getStatusByObjectTypeAndGroupId(Long objectId, Integer objectType, Long groupId, Integer mapType);

	/**
	 * 获取车辆诊断信息
	 * @param carId 车辆id
	 * @return CarDiagnosisResDto
	 */
	CarDiagnosisResDto getCarDiagnosisByCarId(Long carId);

	/**
	 * 根据imei获取车辆状态
	 * @param imei    imei号
	 * @param mapType 地图类型
	 */
	CarStatusDto getCarStatusByImei(String imei, Integer mapType);

	Map<String, MonitorStatusVo> getMonitorStatus(List<String> imeiList, Integer mapType);

	Map<String, MonitorStatusVo> getCarStatusVoMap(List<String> imeiList, Integer mapType);

	int getOfflineAlarmSwitchValue(String carAlarmSwitches);

	List<com.swd.ljdw.api.pojo.device.CarStatusDto> getStatusByGroupId(Long targetEntId, Long groupId, Integer mapType);
}