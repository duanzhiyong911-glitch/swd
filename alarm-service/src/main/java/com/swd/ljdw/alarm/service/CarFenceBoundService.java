package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.dto.req.GroupFenceBoundDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.CarFenceBound;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 电子围栏车辆绑定service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarFenceBoundService {
	
	/**
	 * 根据车辆电子围栏id分组查询
	 * @param params
	 * @return
	 */
	List<CarFenceSta> groupByCarFenceId(List<Long> carFenceIds);

	/**
	 * 根据车辆id查询绑定
	 * @param carId
	 * @return
	 */
	List<CarFenceBound> getByCarId(Long carId);

	/**
	 * 查询绑定分页数据
	 * @param page
	 * @param carId
	 * @param mapType
	 * @return
	 */
	IPage<CarFenceVo> queryCarFencePage(Page<CarFenceBound> page, Long carId, Integer mapType);

	List<CarFenceBound> getByCarFenceId(Long carFenceId);

	CarFenceBound getByCarFenceIdAndCarId(Long carFenceId, Long carId);

	List<CarFenceBound> getByCarIdsAndFencId(List<Long> carIds, Long carFenceId);

	JsonResult<List<RemoteCarResDto>> queryPage(Long deptId, Long carFenceId, Boolean bound, Integer pageIndex, Integer pageSize);
	JsonResult<List<TreeCarVo>> queryCarFenceBoundPage(Long deptId, Long carFenceId, Boolean bound, Integer pageIndex, Integer pageSize, Long carId, TokenUser tokenUser);

	IPage<CarFenceBound> queryBoundPageByCarFenceId(Page<CarFenceBound> page, Long carFenceId);

	List<CarFenceBound> getByCarFenceIdAndUserId(Long carFenceId, Boolean includeSubFlag, TokenUser user);

//	List<CarVo> getCarByFenceIdAndUserId(Long userId, Long carFenceId, Integer mapType, String search);

	List<CarVo> getCarByFenceIdAndObjectType(Long objectId, Integer objectType, Long carFenceId, Integer mapType, String search);

	List<CarFenceBound> getByCarFenceIdAndCarIds(Long carFenceId, List<Long> carIdList);

	void addBatchAndSyn(List<CarFenceBound> carFenceBounds);

	void addBatch(List<CarFenceBound> carFenceBounds);

	@Transactional
	void boundBatchFence(Long carId, List<Long> carFenceIdArray);

	@Transactional(rollbackFor = Exception.class)
	void addBatchAndSyn(Long carId, List<Long> carFenceIds);

	List<CarFenceBound> getByCarFenceIdsAndCarId(Long carId, List<Long> carFenceIds);

	void addCarFenceBoundBatch(Long carId, List<Long> carFenceIds);

	void delAndSynForCarBatch(Long carFenceId, List<Long> carIdList);

	void delBatch(Long carFenceId, List<Long> carIds);

	void delBatchAndSyn(Long carId, List<Long> carFenceIds);

	void delByCarFenceIdsAndCarId(List<Long> carFenceIds, Long carId);

    List<Long> getCarFenceIdsByUserIdAndCarId(Long userId, Long carId);

    List<GroupFenceBoundVo> queryGroupBound(Long carFenceId, Long carId, String search);

    void boundBatch(Long carFenceId, String carIds);

	List<CarGroupVo> getCarGroupAndStatusByObjectType(Long objectId, Integer objectType, Integer orderType, Long groupId, Integer mapType, Long carFenceId, TokenUser userToken);

	List<GroupFenceBoundVo> getBoundGroup(GroupFenceBoundDto req, TokenUser user);

	List<TreeCarVo> searchCarWithStatus(Long entId, Boolean recursion, String name, Integer mapType, Long carFenceId, TokenUser userToken);

	void boundBatch(Long carFenceId, String carIds, Long entId);

	boolean isBoundCar (Long carId, Long carFenceId, Long fenceObjectId);

	List<CarFenceBound> getFenceBoundCarsByFenceIds (List<Long> fenceIds);
}