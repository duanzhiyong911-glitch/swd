package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Image;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author admin
 */
@Mapper
public interface ImageDao{
	
	/**
	 * 新增记录，去掉imageContent，图片内容在minio中获取
	 * @param image image实体
	 */
	void insert(Image image);

	/**
	 * 根据用户id查询，不返回imageContent，图片内容跟据url在minio中获取
	 * @param imageId 消息id
	 * @return image实体
	 */
	Image getById(String imageId);

	/**删除图片*/
	void del(String imageId);

	/**
	 * 根据id查询url
	 * @param imageId 图片id
	 * @return url
	 */
	Image getUrlByImageId(String imageId);

	@Deprecated
	List<String> getTop10Id();

	@Deprecated
	void updateUrl(@Param("url") String url, @Param("imageId") String imageId);

	/**
	 * 通过用户类型和用户id查询objectName
	 * @param type 用户类型
	 * @param id 用户id
	 * @return objectName
	 */
	String selectUnionUserImage(@Param("type") Integer type,@Param("id") Long id);

	/**
	 * 获取最新的number张用户头像
	 * @param number 数量
	 * @return 头像地址
	 */
	List<String> selectUnionUserImageLatest(Integer number);
}
