package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.po.CarFenceBound;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 电子围栏车辆绑定dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
public interface CarFenceBoundMapper  extends BaseMapper<CarFenceBound> {
	
	/**
	 * 根据carFenceId查询
	 * @param carFenceId
	 * @return
	 */
	List<CarFenceBound> getByCarFenceId(Long carFenceId);

	/**
	 * 根据围栏id和用户id查询
	 * @param params
	 * @return
	 */
	List<CarFenceBound> getByCarFenceIdAndUserId(Map<String,Object> params);

	/**
	 * 根据围栏id和用户id查询
	 * @param params
	 * @return
	 */
	List<CarFenceBound> getByCarFenceIdAndSubFlag(Map<String,Object> params);


	/**
	 * 根据用户id和车辆id获取围栏id
	 * @return
	 */
	List<Long> getCarFenceIdsByUserIdAndCarId(Map<String, Object> params);
	
	/**
	 * 根据车辆id查询绑定
	 * @param carId
	 * @return
	 */
	List<CarFenceBound> getByCarId(Long carId);
	
	/**
	 * 根据围栏id车车辆id查询
	 * @param params
	 * @return
	 */
	CarFenceBound getByCarFenceIdAndCarId(Map<String,Object> params);
	
	/**
	 * 批量添加
	 * @param carFenceBounds
	 */
	void addBatch(List<CarFenceBound> carFenceBounds);
	
	/**
	 * 批量删除
	 * @param params
	 */
	void delBatch(Map<String,Object> params);

	/**
	 * 批量删除
	 * @param params
	 */
	void delByCarFenceIdsAndCarId(Map<String, Object> params);
	
	/**
	 * 根据电子围栏id和车辆id批量查询
	 * @param params
	 * @return
	 */
	List<CarFenceBound> getByCarFenceIdAndCarIds(Map<String,Object> params);

	/**
	 * 根据围栏ids和车辆id批量查询
	 * @param params
	 * @return
	 */
	List<CarFenceBound> getByCarFenceIdsAndCarId(Map<String, Object> params);

	/**
	 * 根据车辆电子围栏id分组查询
	 * @param params
	 * @return
	 */
	List<CarFenceSta> groupByCarFenceId(Map<String,Object> params);

	List<CarFenceBound> getByCarIdsAndFencId(Map<String, Object> params);

	IPage<CarFenceBound> queryBoundPageByFenceId(Page<CarFenceBound> page, @Param("carFenceId") Long carFenceId);

	IPage<CarFenceBound> queryBoundPageByCarId(Page<CarFenceBound> page, @Param("carId") Long carId);

    List<Long> getCarIdsByCarFenceIdAndCarId(@Param("carFenceId") Long carFenceId, @Param("carId") Long carId);

	CarFenceBound getBoundFenceRecord (@Param ("carId") Long carId, @Param ("carFenceId") Long carFenceId, @Param ("fenceObjectId") Long fenceObjectId);
}