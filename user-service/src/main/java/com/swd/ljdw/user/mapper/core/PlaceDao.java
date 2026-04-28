package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Place;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 地点dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface PlaceDao {
	/**
	 * 添加
	 * @param place
	 * @return
	 */
	Integer insert(@Param("place") Place place);
	
	/**
	 * 根据用户查询
	 *
	 * @param objectId   部门id
	 * @param objectType
	 * @return List<Place>
	 */
	List<Place> getByObject(@Param("objectId") Long objectId,@Param("objectType") Integer objectType);


	List<Place> getContainSubByUser(Map<String,Object> params);

	/**
	 * 根据id查询
	 * @param placeId
	 * @return
	 */
	Place getById(@Param("placeId")Integer placeId);

	List<Place> getByGroupId(@Param("groupIds")List<Integer> groupIds);
	
	/**
	 * 更新
	 * @param place
	 */
	void update(@Param("place") Place place);
	
	/**
	 * 删除
	 * @param placeId
	 */
	void delete(@Param("placeId")Integer placeId);

	/**
	 * 批量添加地点
	 * @param placeList
	 */
    void addBatch(@Param("list") List<Place> placeList);
}