package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.mapper.core.ImageDao;
import com.swd.ljdw.user.mapper.core.UserImageDao;
import com.swd.ljdw.user.oss.AliOSSUtil;
import com.swd.ljdw.user.entity.pojo.UserImage;
import com.swd.ljdw.user.service.UserImageService;
import com.swd.ljdw.user.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("userImageService")  
public class UserImageServiceImpl implements UserImageService {  
	@Autowired 
    private UserImageDao userImageDao;

	@Autowired
	private ImageDao imageDao;

	@Value("${oss.accessEndpoint}")
	private String ossUrl;

	@Override
	public void insert(UserImage userImage) {
		userImageDao.insert(userImage);
	}

	@Override
	public void edit(UserImage userImage) {
		userImageDao.edit(userImage);
	}

	@Override
	public UserImage getByTypeAndId(Integer fkIdType, Long fkId) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("fkIdType", fkIdType);
		params.put("fkId", fkId);
		
		return userImageDao.getByTypeAndId(params);
	}

	@Override
	public String getUserImageUrl(Integer fkIdType, Long fkId) {
		String objectName = imageDao.selectUnionUserImage(fkIdType, fkId);
		return StringUtil.isNotEmpty(objectName) ? ossUrl + imageDao.selectUnionUserImage(fkIdType, fkId) : null;
	}

	@Override
	public List<String> getUserImageUrlRandom(Integer number) {
		List<String> objectNameList = imageDao.selectUnionUserImageLatest(number);
		ArrayList<String> imageUrl = new ArrayList<>();
		for (String s : objectNameList) {
			//判断object是否存在
			if(AliOSSUtil.isFileExist(s)){
				String tmp = ossUrl + s;
				imageUrl.add(tmp);
			}
		}
		return imageUrl;
	}

	@Override
	public List<String> getUserImageIdRandom(Integer limitSize) {
		return userImageDao.getUserImageIdRandom(limitSize);
	}

}  