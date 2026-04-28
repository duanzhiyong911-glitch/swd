package com.swd.ljdw.user.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.OssTypeConstant;
import com.swd.ljdw.user.mapper.core.ImageDao;
import com.swd.ljdw.user.minio.MinIoUtils;
import com.swd.ljdw.user.oss.AliOSSUtil;
import com.swd.ljdw.user.entity.pojo.Image;
import com.swd.ljdw.user.entity.pojo.UserImage;
import com.swd.ljdw.user.service.ImageService;
import com.swd.ljdw.user.service.UserImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.UUID;

@Service("imageService")  
public class ImageServiceImpl implements ImageService {  
	@Autowired 
    private ImageDao imageDao;
	@Autowired 
	private UserImageService userImageService;

	@Override
	public String add(String imageType, MultipartFile file) {
		String imageId = UUID.randomUUID().toString();
		Image image=new Image();
		image.setImageId(imageId);
		image.setImageType(imageType);
		image.setCreateTime(DateTimeUtil.getNowTime());
		//上传文件到minio
		String objectName = "images/"+DateUtil.format(new Date(), DatePattern.SIMPLE_MONTH_PATTERN)+"/"+imageId+file.getOriginalFilename();
		image.setUrl(objectName);

//		MinIoUtils.putObject(file, objectName, imageType);
		image.setOssType(OssTypeConstant.aliOss);
		AliOSSUtil.upload(file, objectName);
		imageDao.insert(image);
		return imageId;
	}

	@Override
	public Image getByImageId(String imageId) {
		Image byImageId = imageDao.getById(imageId);
		if(byImageId==null){
			return null;
		}
		try {
			if (OssTypeConstant.miIo.equals(byImageId.getOssType())){
				InputStream input = MinIoUtils.getObject(byImageId.getUrl());
				byte[] bytes = toByteArray(input);
				byImageId.setImageContent(bytes);
			}else {
				byte[] bytes = AliOSSUtil.downloadFileToByte(byImageId.getUrl());
				byImageId.setImageContent(bytes);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return byImageId;
	}

	private  byte[] toByteArray(InputStream input) throws IOException {
		if(input == null){
			return new byte[0];
		}
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		byte[] buffer = new byte[1024*4];
		int n = 0;
		while (-1 != (n = input.read(buffer))) {
			output.write(buffer, 0, n);
		}
		return output.toByteArray();
	}

	@Override
	public void del(String imageId) {
		Image urlByImageId = imageDao.getUrlByImageId(imageId);
		if( CharSequenceUtil.isNotBlank(urlByImageId.getUrl())){
			if (OssTypeConstant.miIo.equals(urlByImageId.getOssType())){
				MinIoUtils.removeObject(urlByImageId.getUrl());
			}else {
				AliOSSUtil.deleteFile(urlByImageId.getUrl());
			}
		}
		imageDao.del(imageId);
	}

	@Override
	@Transactional
	public String addAndBound(Integer type, Long id, String imageType, MultipartFile file) {
		String imageId=add(imageType,file);
		
		/**判断是否已经绑定图片*/
		UserImage userImage=userImageService.getByTypeAndId(type, id);
		if(userImage!=null){
			/**删除旧图片*/
			del(userImage.getImageId());
			
			/**更新绑定*/
			userImage.setImageId(imageId);
			userImage.setUpdateTime(System.currentTimeMillis());
			
			userImageService.edit(userImage);
		}else{
			/**新加绑定*/
			userImage=new UserImage();
			userImage.setFkIdType(type);
			userImage.setFkId(id);
			userImage.setImageId(imageId);
			userImage.setUpdateTime(System.currentTimeMillis());
			
			userImageService.insert(userImage);
		}
		
		return imageId;
		
	}

	@Override
	public void insert(Image image) {
		imageDao.insert(image);
	}

	@Override
	public Image getUrlByImageId(String imageId) {
		return imageDao.getUrlByImageId(imageId);
	}
}  