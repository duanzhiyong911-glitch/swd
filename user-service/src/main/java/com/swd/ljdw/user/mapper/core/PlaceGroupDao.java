package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.PlaceGroup;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 地点分组dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface PlaceGroupDao {
	/**
	 * 添加
	 * @param placeGroup
	 * @return
	 */
	Integer insert(@Param("placeGroup") PlaceGroup placeGroup);
	
	/**
	 * 根据用户查询
	 * @param params
	 * @return
	 */
	List<PlaceGroup> getByObject(@Param("targetObjectId") Long targetObjectId,@Param("objectType") Integer objectType);

	/**
	 * 根据用户查询 包含子级
	 * @param params
	 * @return
	 */
	List<PlaceGroup> getContainSubByUser(Map<String,Object> params);
	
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
	void update(@Param("placeGroup") PlaceGroup placeGroup);
	
	/**
	 * 删除
	 * @param placeGroupId
	 */
	void delete(Integer placeGroupId);

    List<PlaceGroup> getByUserAndName(Map<String, Object> params);
}