package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.po.Image;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author admin
 */
@Mapper
public interface ImageDao {
	
	/**
	 * 新增记录，去掉imageContent，图片内容在minio中获取
	 * @param image image实体
	 */
	void insert(@Param("image")Image image);

	/**
	 * 根据用户id查询，不返回imageContent，图片内容跟据url在minio中获取
	 * @param imageId 消息id
	 * @return image实体
	 */
	Image getById(@Param("imageId")String imageId);

	/**删除图片*/
	void del(@Param("imageId")String imageId);

	/**
	 * 根据id查询url
	 * @param imageId 图片id
	 * @return url
	 */
	Image getUrlByImageId(@Param("imageId")String imageId);

	List<String> getUrlByImageIds(@Param("imageIds") List<String> imageIds);

	/**
	 * 根据图片id批量查询图片信息
	 * @param imageIds 图片id列表
	 * @return 图片信息列表
	 */
	List<Image> batchQueryByImageIds (@Param("imageIds") List<String> imageIds);
}
