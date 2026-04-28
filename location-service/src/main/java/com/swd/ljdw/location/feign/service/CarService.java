package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteFleetCarSta;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.dto.CarGroupReqDto;

import java.util.List;
import java.util.Map;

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
	/**
	 * 获取IMEI
	 * @param carId
	 * @return
	 */
	String getImei(Long carId);

	/**
	 * 根据用户id和组id查询
	 * @param userId
	 * @param carGroupId
	 * @return
	 */
	List<CarDto> queryByUserIdAndGroupIdPage(Long userId, Long carGroupId);

	/**
	 * 根据用户和分组获取车辆
	 * @author saiuna
	 * @Date: 2021/3/2  9:40
	 */
    List<CarDto> getCarByUserAndGroupId(Long objectId, Integer objectType, Long groupId, Boolean active);

	/**
	 * 根据用户和分组获取车辆
	 * @author saiuna
	 * @Date: 2021/3/2  9:40
	 */
	JsonResult<List<RemoteCarResDto>> getCarByEntIdAndGroupId(Long objectId, Integer objectType, Long groupId, Boolean active);
	/**
	 * 获取含服务时间的基础信息
	 * @author saiuna
	 * @Date: 2021/6/8  12:41
	 */
	CarDto getBasebyImei(String imei);

	/**
	 * 获取基础车辆信息  >> imei,carId, 时间字段
	 * @author saiuna
	 * @Date: 2021/2/23  18:42
	 */
	CarDto getBasebyCarId(Long carId);

	/**
	 * 根据imei号查找
	 * @param imei
	 * @return
	 */
	CarDto getByImei(String imei);

	List<String> getActiveImeisByUser(Long userId);

	/**
	 * 根据用户id查询
	 * @param userId
	 * @return
	 */
	List<CarDto> getByUserId(Long userId);

	/**
	 * 根据用户 获取（含下级的）已激活的设备车辆
	 * @author saiuna
	 * @Date: 2021/3/9  13:45
	 */
	List<CarDto> getCarsWithSub(Long userId);
	/**
	 * 根据基础条件获取车辆的基本信息
	 * @author saiuna
	 * @Date: 2021/4/7  15:48
	 */
	List<CarDto> getCarsByBaseCndition(CarGroupReqDto req);

	/**
     * 获取最新的一辆车
     * @Date: 2021/2/1  14:04
     */
	CarDto getNewCarbyUser(Long userId);

	/**
	 * 获取最新的一辆车
	 * @Date: 2021/2/1  14:04
	 */
	CarDto getNewCarbyObjectId(Long objectId, Integer objectType);
	/**
	 * 获取用户已激活的设备数量
	 */
	Integer getActiveCountByUserId(Long userId);

	/**
	 * 获取组织已激活的设备数量
	 */
	Integer getActiveCountByEntId(Long entId);
	/**
	 * 获取用户已激活的设备
	 */
	List<CarDto> getActiveByUserId(Long userId,int pageIndex, int pageSize);


	List<CarDto> getCarUserByCarIds(List<Long> carIds);

	List<CarDto> getByImeis(List<String> imeis);

	List<String> getImeisByUser(Long userId, Boolean isActice);

	JsonResult<List<RemoteCarResDto>> queryAllImeisByEntIdAndGroupId(Long entId, Long groupId, Integer pageNO, Integer rowCount);
	List<RemoteCarResDto> getAllDeviceByEntId(long entId, Integer pageIndex, Integer pageSize);
	List<Long> queryAllCarIdsByDeptIdAndGroupId(long deptId,Long groupId);

	RemoteFleetCarSta queryOfflineCarByImei(String imei);

	List<CarDto> getCarsByObjectTypeLimit(List<Long> objectIds, Integer objectType, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes);

	List<CarDto> getCarsBySubFlagLimit(Long entId, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes, Integer subFlag, String parentLink);

	List<CarDto> queryByObjectTypeAndNameAndImei(List<Long> objectIds, Integer objectType, String searchContent, Integer pageSize, Integer pageIndex);

	List<CarDto> queryBySubFlagAndNameAndImei(Long entId, String searchContent, Integer pageSize, Integer pageIndex, Integer subFlag, String parentLink);

	List<CarDto> getActiveByEntId(Long entId, Integer pageIndex, Integer pageSize);

    Integer getActiveImeisCount();
	
	List<String> getActiveImeisByPage(Map<String, Object> page);

	List<CarDto> getCarsByUserIdMachineTypeId(List<Long> allChildId, Integer machineTypeId);
}