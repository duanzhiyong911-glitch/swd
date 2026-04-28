package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.po.CarFence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 多车辆电子围栏dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
public interface CarFenceMapper extends BaseMapper<CarFence> {
	
	List<CarFence> getByUserIdAndUserType(Map<String,Object> params);

	List<CarFence> getSimpleInfoByUserIdAndUserType(Map<String,Object> params);

	/**
	 * 根据id查询
	 * @param carFenceId
	 * @return
	 */
	CarFence getById(Long carFenceId);
	
	/**
	 * 批量查询
	 * @param carFenceIds 围栏id
	 * @return CarFence
	 */
	List<CarFence> getByIds(@Param("carFenceIds") List<Long> carFenceIds);

	/**
	 * 更新
	 * @param carFence
	 */
	void update(CarFence carFence);
	
	/**
	 * 删除
	 * @param carFenceId
	 */
	void del(@Param("carFenceId")Long carFenceId);

	/**
	 * 根据用户id分页查询总数
	 * @param params
	 * @return
	 */
	Integer queryByUserIdPageCount(Map<String,Object> params);
	
	/**
	 * 根据用户id分页查询
	 * @param params
	 * @return
	 */
	IPage<CarFence> queryByDeptIdPage(Page<CarFence> page, @Param("params") Map<String, Object> params);

	IPage<CarFence> queryByUserIdPageBoundFirst(Page<CarFence> page, @Param("params") Map<String,Object> params);

	List<CarFence> getByObjectIdAndObjectType(@Param("objectId") Long objectId, @Param("objectType") Integer objectType);
}