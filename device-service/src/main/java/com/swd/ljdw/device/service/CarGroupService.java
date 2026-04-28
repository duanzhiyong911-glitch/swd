package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.*;

import java.util.List;

/**
 * 车辆分组service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarGroupService {  
	/**
     * 添加
     *
     * @param tokenUser
     * @param carGroupDto 传输实体
     * @return 插入数量
     */
	Long insert(TokenUser tokenUser, CarGroupDto carGroupDto);
	
	/**
	 * 批量添加
	 * @param carGroups 分组信息列表
	 */
	void addBatch(List<CarGroupMsgDto> carGroups);
	
	/**
	 * 根据用户id查询
	 * @param userId 用户id
	 * @return List<CarGroupDto>
	 */
	List<CarGroupDto> getByEntId(Long entId);

	/**
	 * 根据用户id查询
	 * @param userId 用户id
	 * @return List<CarGroupDto>
	 */
	List<CarGroupDto> getByEntIds(ListCarGroupsByEntIdsReq req);

	List<CarGroupDto> getByObjectId(Long objectId, Integer objectType, String lang);

	List<CarGroupDto> getByObjectIdsAndGroupIds(Long objectId, Integer objectType, String lang, List<Long> groupIds, Boolean subFlag);

	List<CarGroupDto> getByObjectIds(List<Long> objectIds, Integer objectType, String lang);
	
	/**
	 * 根据carGroupId查询
	 * @param carGroupId 分组id
	 * @return CarGroupDto
	 */
	CarGroupDto getByCarGroupId(Long carGroupId);
	
	/**
	 * 更新
	 * @param carGroupDto 传输实体
	 */
	void update(CarGroupDto carGroupDto);
	
	/**
	 * 批量更新
	 * @param carGroupDtoList 设备分组列表
	 */
	void updateBatch(List<CarGroupDto> carGroupDtoList);

	/**
	 * 修改分组排序
	 * @param carGroupDragSortDto 分组排序对象
	 * @param user 用户
	 */
	void updateSort(CarGroupDragSortDto carGroupDragSortDto, TokenUser user);
	
	/**
	 * 删除
	 * @param carGroupId 分组id
	 */
	void del(Long carGroupId, TokenUser tokenUser);
	
	/**
	 * 添加车辆
	 * @param carGroupId 分组id
	 * @param carId 设备id
	 */
	void reSetCarAndGroupRelation(Long carGroupId, Long carId);
	
	/**
	 * 转移设备到指定分组
	 * @param carGroupId
	 * @param carId
	 */
	void moveCarToGroup(Long carGroupId,Long carId,TokenUser user);
	
	/**
	 * 检查车辆和分组是否归属同一代理商
	 * @param carGroupId
	 * @param carId
	 */
	void checkCarAndGroup(Long carGroupId,Long carId, TokenUser tokenUser);

	/**
	 * 根据id批量查询
	 * @param carGroupIds
	 * @return
	 */
	List<CarGroupDto> getByCarGroupIdBatch(List<Long> carGroupIds);

	/**
	 * 批量转移分组接口
	 * @param carGroupId 分组id
	 * @param carIds 设备id列表
	 */
	void moveCarToGroupBatch(Long carGroupId, List<Long> carIds, TokenUser tokenUser);

	/**
	 * 判断是否有权限
	 * @param carGroupId 分组id
	 * @param carIds 设备id列表
	 */
	void checkCarAndGroupBatch(Long carGroupId, List<Long> carIds,TokenUser tokenUser);


	/**
	 * 获取分组及分组下的设备信息
	 * @param req 请求
	 * @author saiuna
	 * @Date: 2021/4/7  15:18
	 * @return List<CarGroupDto>
	 */
	List<CarGroupDto> getCarGroups(CarGroupReq req, String lang);

	/**
	 * 根据用户id查询车辆分组id
	 * @param deptId 部门id
	 * @return List<Integer>
	 */
	List<Long> getCarGroupIdsByDeptId(Long deptId);

	/**
	 * 根据用户id查询车辆分组
	 * @param deptId 部门id
	 * @return List<Integer>
	 */
	List<CarGroupDto> getCarGroupByEntId(Long entId, String lang);

    List<CarGroupDto> getAllCarGroup(TokenUser tokenUser);

	List<CarGroupDto> getAllCarGroupByEntId(Long entId, String lang);

	List<CarGroupDto> listCarGroupByEntId(TokenUser tokenUser, Long entId);
}