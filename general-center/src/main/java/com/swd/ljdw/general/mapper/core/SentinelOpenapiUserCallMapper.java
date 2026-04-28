package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.po.GeoKeyClientLog;
import com.swd.ljdw.general.entity.po.Image;
import com.swd.ljdw.general.entity.po.SentinelOpenapiUserCall;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author admin
 */
@Mapper
public interface SentinelOpenapiUserCallMapper {
	
	/**
	 * 新增记录，去掉imageContent，图片内容在minio中获取
	 * @param image image实体
	 */
	void insert(@Param("call")SentinelOpenapiUserCall call);

	/**
	 * 根据用户id查询，不返回imageContent，图片内容跟据url在minio中获取
	 * @param imageId 消息id
	 * @return image实体
	 */
	List<SentinelOpenapiUserCall> getByKeys(@Param("keys")List<String> keys);

	Integer insertBatch(@Param("list") List<SentinelOpenapiUserCall> list);


	void deleteByRedisKeys(@Param("keys")List<String> keys);
}
