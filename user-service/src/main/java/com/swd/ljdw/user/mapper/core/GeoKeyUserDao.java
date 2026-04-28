package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.pojo.GeoKeyUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * geo key User
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface GeoKeyUserDao {
	/**
	 * 添加
	 * @param geoKey
	 * @return
	 */
	void insert(GeoKeyUser geoKeyUser);
	
	/**
	 * 查询是否绑定
	 * @param params
	 * @return
	 */
	GeoKeyUser getIsBound(Map<String,Object> params);
	
	/**
	 * 删除
	 * @param params
	 */
	void del(Map<String,Object> params);
	
	/**
	 * 分页查询总数
	 * @param params
	 * @return
	 */
	Integer queryByPageCount(Map<String,Object> params);
	
	/**
	 * 查询分页数据
	 * @param params
	 * @return
	 */
	List<GeoKeyUser> queryByPage(Map<String,Object> params);
	
	/**
	 * 按geoKeyId进行查询
	 */
	List<GeoKeyUser> queryByUserId(Map<String,Object> params);

	List<GeoKeyUser> queryByUserIds(@Param("fkIds") List<Long> fkIds);

	/**
	 *  按geoKeyId 删除关联关系
	 * @author: saiuna
	 * @Date:
	 */
    void deleteBygeoKeyId(@Param("geoKeyId") Integer geoKeyId);

	void update(GeoKeyUser params);

	GeoKeyUser selectOne(GeoKeyUser geoKeyUser);
}