package com.swd.ljdw.user.service;
  
import com.swd.ljdw.user.entity.pojo.UserImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户头像service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface UserImageService {  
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
	 * @param type
	 * @param id
	 * @return
	 */
	UserImage getByTypeAndId(Integer type,Long id);
	/**
	 * 获取用户头像地址
	 * @param type 用户类型
	 * @param id 用户id
	 * @return 头像地址
	 */
    String getUserImageUrl(Integer type, Long id);
	/**
	 * 批量获取用户头像地址
	 * @param number 数量
	 * @return 头像地址
	 */
    List<String> getUserImageUrlRandom(Integer number);

	List<String> getUserImageIdRandom(Integer limitSize);

}