package com.swd.ljdw.user.service;
  
import com.swd.ljdw.user.entity.pojo.Image;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图片service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface ImageService {

	/**
	 * 添加图片
	 * @param imageType
	 * @param file
	 * @return
	 */
	String add(String imageType, MultipartFile file);

	/**
	 * 根据图片id查询
	 * @param imageId
	 * @return
	 */
	Image getByImageId(String imageId);
	
	/**
	 * 删除图片
	 * @param imageId
	 */
	void del(String imageId);
	
	/**
	 * 添加图片并绑定用户
	 * @param type
	 * @param id
	 * @param imageType
	 * @param imageFiles
	 */
	String addAndBound(Integer type,Long id,String imageType,MultipartFile file);

	/**
	 * 添加图片
	 * @param image 图片
	 */
	void insert(Image image);

	/**
	 * 根据id查询url
	 * @param imageId 图片id
	 * @return url
	 */
	Image getUrlByImageId(String imageId);

}  