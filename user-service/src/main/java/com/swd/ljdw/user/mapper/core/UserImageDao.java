package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.UserImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户头像dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
public interface UserImageDao {
	/**
	 * 添加
	 * @param userImage
	 */
	void insert(UserImage userImage);
	
	/**
	 * 编辑
	 * @param userImage
	 */
	void edit(UserImage userImage);
	
	/**
	 * 根据类型和id查询
	 * @param params
	 * @return
	 */
	UserImage getByTypeAndId(Map<String,Object> params);

	List<String> getUserImageIdRandom(@Param("limitSize") Integer limitSize);
}