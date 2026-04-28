package com.swd.ljdw.user.service;
  
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.PlaceGroup;

import java.util.List;

/**
 * 地点分组service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface PlaceGroupService {  
	/**
	 * 添加
	 * @param placeGroup
	 * @return
	 */
	Long insert(PlaceGroup placeGroup);
	
	/**
	 * 根据用户查询
	 *
	 * @param targetObjectId
	 * @param objectType
	 * @return
	 */
	List<PlaceGroup> getByObject(Long targetObjectId, Integer objectType);

	/**
	 * 根据用户 和分组名称查询
	 * @param userType
	 * @param userId
	 * @return
	 */
	List<PlaceGroup> getByObjectTypeAndName(Integer objectType, Long objectId, String groupName);
	
	/**
	 * 根据id查询
	 * @param placeGroupId
	 * @return
	 */
	PlaceGroup getById(Long placeGroupId);
	
	/** 
	 * 更新
	 * @param placeGroup
	 */
	void update(PlaceGroup placeGroup);
	
	/**
	 * 删除
	 * @param placeGroupId
	 */
	void delete(Integer placeGroupId);

    List<PlaceGroup> getPalceAndGroupByObjectType(TokenUser userToken, Integer mapType, Long targetObjectId, Integer objectType);

	List<PlaceGroup> query(String name, Integer mapType, Long targetObjectId, Integer objectType, TokenUser userToken);
}