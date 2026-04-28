package com.swd.ljdw.user.service;
  
import com.swd.ljdw.user.entity.pojo.GeoKeyUser;

import java.util.List;

/**
 * GeoKeyservice
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface GeoKeyUserService {  
	
	/**
	 * 添加
	 * @param geoKey
	 * @return
	 */
	void insert(GeoKeyUser geoKeyUser);
	
	/**
	 * 查询是否绑定
	 * @param userType
	 * @param userId
	 * @param geoKeyId
	 * @return
	 */
	GeoKeyUser getIsBound(Integer userType,Long userId,Integer geoKeyId);
	
	/**
	 * 删除
	 * @param fkIdType
	 * @param fkId
	 * @param geoKeyId
	 */
	void del(Integer fkIdType,Long fkId,Integer geoKeyId);
	
	/**
	 * 分页查询总数
	 * @return
	 */
	Integer queryByPageCount(Integer geoKeyId);
	
	/**
	 * 查询分页数据
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<GeoKeyUser> queryByPage(Integer geoKeyId,Integer rowCount,Integer pageNO);
	
	/**
	 * 按geoKeyId进行查询
	 */
	List<GeoKeyUser> queryByUserId(Long userId);

	/**
	 * 按geoKeyId进行查询
	 */
	List<GeoKeyUser> queryByUserIds(List<Long> entIds);

	void update(GeoKeyUser params);

	GeoKeyUser selectOne(GeoKeyUser geoKeyUser);
}