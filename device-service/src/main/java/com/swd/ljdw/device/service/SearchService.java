package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.SearchForAllocationByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForRefillByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForUpgradeByImeiReqDto;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.pojo.CarStatusGroup;
import com.swd.ljdw.device.entity.pojo.query.CarSearchReq;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarGroup;
import com.swd.ljdw.device.entity.pojo.vo.MixInfoVo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 搜索service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface SearchService {  
	/**
	 * 根据设备名称或者车牌号搜索
	 * @param userId
	 * @param targetUserId
	 * @param recursion
	 * @param name
	 * @return
	 */
	TreeCarGroup searchByNameOrCarNOOrImei(Long userId,Long targetUserId,Boolean recursion,String name);
	
	/**
	 * 搜索车辆
	 *
	 * @param user
	 * @param recursion
	 * @param name
	 * @return
	 */
	List<TreeCar> searchCars(TokenUser user, Boolean recursion, String name, Integer mapType, Long entId);
	
	/**
	 * 根据设备名称或者IMEI搜索
	 * @param userId
	 * @param name
	 * @return
	 */
	List<TreeCar> searchByNameOrImei(TokenUser user,String name);
	
	/**
	 * 获取车辆的父id
	 * @param userId
	 * @param carId
	 * @return
	 */
	List<String> getCarParentId(TokenUser user, Long carId);
	
	/**
	 * 获取用户父id
	 * @param userId
	 * @param targetUserId
	 * @return
	 */
	List<Long> getEntParentId(Long entId, Long targetEntId);
	
	/**
	 * 根据设备名称或者IMEI查询
	 * @param condition
	 * @return
	 */
	List<CarDto> queryByMachineNameOrImei(Long userId, String condition, Long parentId);

	/**
     * 根据设备名称、IMEI分别查询并合并数据，前台下拉列表使用
     *
     * @param isAdmin
     * @param user      当前用户所在组织id
     * @param condition 设备名称 or imei
     * @return 设备名称 or imei列表
     */
	List<MixInfoVo> queryByMachineNameOrImeiType(boolean isAdmin, TokenUser user, String condition);
	
	/**
	 * 根据设备名称或者IMEI查询分页
	 */
	JsonResult<List<CarDto>> queryByMachineNameOrImeiPageAndCount(TokenUser user, String condition, Integer rowCount, Integer pageNO);
	
	/**
	 * 根据设备名称或者IMEI SIM号 carNO 查询分页
	 * @param userId
	 * @param condition
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	Map<String, Object>queryByMNameOrImeiOrSimOrCarNOPageAndCount(Long userId,String condition,Integer rowCount,Integer pageNO);

	
	/**
	 * 根据用户名或者登录名查询
	 * @param userId
	 * @param condition
	 * @return
	 */
	List<UserDto> queryByUserNameOrName(Long userId, String condition);

	/**
	 * 根据组织名称模糊查询
	 *
	 * @param isAdmin   是否是管理员
	 * @param user      用户信息
	 * @param condition 组织名
	 * @param size      返回数目
	 * @return 组织id列表
	 */
	List<MixInfoVo> queryByEntName(Boolean isAdmin, TokenUser user, String condition, Integer size);

	/**
	 * 根据用户名或者登录名查询分页
	 */
	Map<String,Object> queryByEntNameOrNamePageAndCount(TokenUser user, String condition, Integer rowCount, Integer pageNO);

    List<CarDto> queryCarWithPage(CarSearchReq map);

    CarStatusGroup queryCarStatusGroup(CarSearchReq req,TokenUser userToken);

    SearchForChangeByImeiResDto searchForChangeByImei(TokenUser tokenUser, Set<String> imeiList);
	
	@Deprecated
    SearchForAllocationByImeiResDto searchForAllocationByImei(TokenUser tokenUser, SearchForAllocationByImeiReqDto searchByImeiReqDto);

    SearchForRefillByImeiResDto searchForRefillByImei(TokenUser tokenUser, SearchForRefillByImeiReqDto reqDto);

	SearchForUpgradeByImeiResDto searchForUpgradeByImei(TokenUser tokenUser, SearchForUpgradeByImeiReqDto reqDto);

	/**
	 * 精确查询设备or组织信息
	 *
	 * @param condition 搜索条件
	 * @param type      查找类型
	 * @param userToken
	 * @return MixInfoVo
	 */
    MixInfoVo getMixInfo(String condition, Integer type, TokenUser userToken);

	List<CarBriefInfoResDto> getDeviceByNameOrImei(TokenUser tokenUser, String queryStr, Integer pageSize, Integer pageIndex, Boolean onlyVideo);

	List<CarBriefInfoResDto> getDeviceByOwner(TokenUser tokenUser, Long id);

    List<TreeCar> searchCarsForFleet(TokenUser userToken, Boolean recursion, String name, Integer mapType, Long entId);

}