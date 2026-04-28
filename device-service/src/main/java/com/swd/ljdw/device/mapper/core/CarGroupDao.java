package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.po.CarGroup;
import com.swd.ljdw.device.entity.dto.CarGroupDragUpdateDto;
import com.swd.ljdw.device.entity.dto.CarGroupMsgDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 车辆分组dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
public interface CarGroupDao {
	/**
	 * 添加
	 * @param carGroupDto 参数对象
	 * @return Integer
	 */
	Integer insert(CarGroupDto carGroupDto);

	/**
	 * 添加
	 * @param carGroup 参数对象
	 * @return Integer
	 */
	Integer insertByCarGroup(@Param("carGroup") CarGroup carGroup);
	
	/**
	 * 批量添加
	 * @param carGroups
	 * @return
	 */
	void addBatch(@Param("list") List<CarGroupMsgDto> carGroups);
	
	/**
	 * 根据用户id查询
	 * @param userId
	 * @return
	 */
	List<CarGroup> getByUserId(@Param("userId") Long userId);

	List<CarGroup> getByObjectId(@Param("objectId") Long objectId, @Param("objectType") Integer objectType);

	List<CarGroup> getByObjectIds(@Param("objectIds") List<Long> objectIds, @Param("objectType") Integer objectType);

	List<CarGroup> getByObjectIdsAndGroupIds(@Param("objectId") Long objectId, @Param("parentLink") String parentLink, @Param("groupIds") List<Long> groupIds);

	/**
	 * 根据部门id计数查询
	 * @param deptId
	 * @return
	 */
	Integer countByEntId(@Param("entId")Long entId);

	/**
	 * 根据ObjectId和ObjectType计数查询
	 * @param objectType
	 * @param objectId
	 * @return
	 */
	Integer countByObjectTypeAndObjectId(@Param("objectType")Integer objectType, @Param("objectId")Long objectId);

	/**
	 * 根据id批量查询
	 * @param carGroupIds
	 * @return
	 */
	List<CarGroupDto> getByCarGroupIdBatch(@Param("carGroupIds")List<Long> carGroupIds);

	/**
	 * 根据id批量查询
	 * @param carGroupIds
	 * @return
	 */
	List<CarGroup> listByCarGroupIdBatch(@Param("carGroupIds")List<Long> carGroupIds);
	/**
	 * 根据carGroupId查询
	 * @param carGroupId
	 * @return
	 */
	CarGroupDto getByCarGroupId(@Param("carGroupId")Long carGroupId);
	
	/**
	 * 更新
	 * @param carGroup
	 */
	void update(CarGroup carGroup);

	/**
	 * 更新顺序
	 * @param carGroup 分组实体
	 */
	void updateSort(CarGroup carGroup);

	/**
	 * 降序
	 * @param carGroupDragUpdateDto 请求参数
	 */
	void updateSortDecr(CarGroupDragUpdateDto carGroupDragUpdateDto);

	/**
	 * 升序
	 * @param carGroupDragUpdateDto 请求参数
	 */
	void updateSortIncr(CarGroupDragUpdateDto carGroupDragUpdateDto);

	/**
	 * 删除
	 * @param carGroupId 分组id
	 */
	void delete(@Param("carGroupId")Long carGroupId);

	/**
	 * 删除分组
	 * @param carGroupDragUpdateDto 参数实体
	 */
	void deleteAndUpdateSort(@Param("updateDto") CarGroupDragUpdateDto carGroupDragUpdateDto);

	/**
	 * 根据用户id查询车辆分组id
	 * @param deptId 部门id
	 * @return List<Integer>
	 */
	List<Long> getCarGroupIdsByEntId(@Param("deptId") Long deptId);

	List<CarGroupDto> getAll(@Param("entId")Long entId);
}