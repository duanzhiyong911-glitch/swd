package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.Place;
import com.swd.ljdw.user.entity.pojo.PlaceDTO;

import java.util.List;

/**
 * 地点service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface PlaceService {  
	/**
	 * 添加
	 *
	 * @param place
	 * @param mapType
	 * @param userToken
	 * @return
	 */
	Integer insert(Place place, Integer mapType, TokenUser userToken);
	
	/**
	 * 根据用户查询
	 *
	 * @param objectId     对象id
	 * @param objectType   对象类型
	 * @return List<Place>
	 */
	List<Place> getByObject(Long objectId, Integer objectType);
	
	/**
	 * 根据id查询
	 * @param placeId
	 * @return
	 */
	Place getById(Integer placeId);

	List<Place> getByGroupIds(List<Integer> groupIds);
	
	/**
	 * 更新
	 * @param place
	 */
	void update(Place place, Integer mapType, TokenUser tokenUser);
	
	/**
	 * 删除
	 * @param placeId
	 */
	void delete(Integer placeId);

	/**
	 * 批量添加
	 * @param placeDTOS
	 * @param userToken
	 */
	void addBatch(List<PlaceDTO> placeDTOS, TokenUser userToken);
}