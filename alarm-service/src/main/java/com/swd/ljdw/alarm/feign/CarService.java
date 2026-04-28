package com.swd.ljdw.alarm.feign;

import com.swd.ljdw.alarm.entity.dto.res.CarGroupVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.TemperatureHumidityAlarm;
import com.swd.ljdw.api.pojo.device.CarGroup;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteFleetCarSta;
import com.swd.ljdw.api.pojo.device.RemoteTemperatureHumidityAlarmDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.result.JsonResult;

import java.util.List;

/**
 * 账户service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarService {

		/**
	 * 根据车辆id查找
	 * @param carId
	 * @return
	 */
	CarDto getByCarId(Long carId);
	
	List<CarVo> getByCarIds(List<Long> carIds);
	JsonResult<Long> getCarIdByImei(String imei);
	
	/**
	 * 根据部门id和组id查找车辆
	 * @param targetDeptId
	 * @param groupId
	 * @return
	 */
	List<CarVo> getByObjectIdAndGroupId(Long targetDeptId, Integer objectType, Long groupId);
	
	/**
	 * 根据组id查找组
	 * @param groupId
	 * @return
	 */
	CarGroupVo getCarGroupById(Long groupId);
	
	/**
	 * 检查温湿度平均值
	 * @param alarmDetail
	 * @param mapType
	 */
	RemoteTemperatureHumidityAlarmDto checkTempAvg(RemoteTemperatureHumidityAlarmDto alarmDetail, Integer mapType);

	/**
	 * 获取对应设备类型的设备id总数
	 * @param machineTypes 事件中心视频设备型号
	 * @return
	 */
	Integer getCarIdsByMachineTypesCount(List<Integer> machineTypes);

	/**
	 * 获取对应设备类型的设备id
	 *
	 * @param machineTypeIds 事件中心视频设备型号
	 * @param offset         偏移量
	 * @param pageSize       页数
	 * @return
	 */
	List<RemoteCarResDto> getCarIdsByMachineTypes(List<Integer> machineTypeIds, Integer offset, Integer pageSize);
}