package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.pojo.GeoKey;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * geo keydao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface GeoKeyDao {
	/**
	 * 添加
	 * @param geoKey
	 * @return
	 */
	Integer insert(GeoKey geoKey);

	/**
	 * 根据GeoKeyid查询
	 * @param geoKeyId
	 * @return
	 */
	GeoKey getByGeoKeyId(Integer geoKeyId);

	GeoKey getGeoKeyWithFunctionId(@Param("geoKeyId") Integer geoKeyId, @Param("functionId") Integer functionId);

	List<GeoKey> getAll();
	/**
	 * 查询返回客户端
	 * @return
	 */
	List<GeoKey> getForClient(Map<String,Object> params);

	/**
	 * 扣减库存
	 * @param geoKeyId
	 */
	Integer updateAmount(Integer geoKeyId);

	/**
	 * 更新
	 * @param geoKey
	 */
	void update(GeoKey geoKey);

	/**
	 * 删除电子围栏
	 * @param geoKeyId
	 */
	void del(Integer geoKeyId);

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
	List<GeoKey> queryByPage(Map<String,Object> params);

	/**
	 * 按周期进行库存量重置
	 */
	Integer updateAmountByPeriod(Map<String,Object> params);

	Integer getListCout(Map<String, Object> map);

	List<GeoKey> getList(Map<String, Object> map);
	List<GeoKey> getExportList(Map<String, Object> map);

	Boolean checkIsExist(String geoKey);

	/**
	 * 按周期进行库存量重置
	 */
	Integer updateAmountByPeriodInt(Integer periodType);

	void updateAmountByGeoKeyId(GeoKey geoKey);

	GeoKey getCustomGeoKey(Map<String, Object> params);
}