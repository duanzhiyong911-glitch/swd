package com.swd.ljdw.general.service.impl;

import cn.hutool.core.date.DateTime;
import com.swd.ljdw.api.pojo.general.DeviceImageDTO;
import com.swd.ljdw.general.constant.OssTypeConstant;
import com.swd.ljdw.general.entity.po.Image;
import com.swd.ljdw.general.mapper.core.ImageDao;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.ImageCommonService;
import com.swd.ljdw.general.service.ImageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author zcone
 */
@Service
@Slf4j
public class ImageServiceImpl implements ImageService {

    @Autowired
    private ImageDao imageDao;

    @Value("${oss.accessEndpoint}")
    private String ossUrl;

    @Resource
    private ImageCommonService imageCommonService;

    @Override
    public String getUrlByImageId(String imageId) {
        Image image = imageDao.getUrlByImageId(imageId);
        if (Objects.isNull(image)){
            return "";
        }
        return image.getUrl();
    }

    @Override
    public List<DeviceImageDTO> getDeviceImageUrlByImageIds (List<String> imageIds) {

        if (CollectionUtils.isEmpty(imageIds)) {
            return Collections.emptyList();
        }
        List<Image> imageList = imageDao.batchQueryByImageIds(imageIds);
        List<DeviceImageDTO> deviceImageDTOList = new ArrayList<>();
        for (Image image : imageList) {
            if(StringUtils.isBlank(image.getUrl())){
                continue;
            }
            String url = imageCommonService.getUrl(image.getUrl());
            DeviceImageDTO deviceImageDTO = new DeviceImageDTO().setImageId(image.getImageId()).setImageUrl(url);
            deviceImageDTOList.add(deviceImageDTO);
        }
        return deviceImageDTOList;
    }


    @Override
    public List<String> selectUnionUserImageLatest(List<String> imageIds) {
        List<String> objectNameList = imageDao.getUrlByImageIds(imageIds);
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
    public String addImageAndBoundDevice(Long deviceId, String imagePath, Integer type, String nowTime) {
        String imageId = null;
        try {
            if (StringUtils.isNotBlank(imagePath)) {
                //插入图片记录
                Image image = new Image();
                int indexOfSlash = imagePath.lastIndexOf("/");
                int indexOfLastDot = imagePath.lastIndexOf(".");
                String imageType = "image/" + imagePath.substring(indexOfLastDot);
                imageId = imagePath.substring(indexOfSlash + 1, indexOfSlash + 36);
                image.setImageId(imageId);
                image.setImageType(imageType);
                image.setCreateTime(nowTime);
                image.setUrl(imagePath);
                image.setOssType(OssTypeConstant.aliOss);
                imageDao.insert(image);
                //图片-设备绑定
            }
        } catch (Exception e){
            log.error("addImageAndBoundDevice error,imagePath:{},deviceId:{},type:{}", imagePath,deviceId,type, e);
        }
        return imageId;
    }
    
    @Override
    public String insertImage(String imagePath) {
        //插入or更新
        DateTime now = DateTime.now();
        //插入图片记录
        Image image = new Image();
        int indexOfSlash = imagePath.lastIndexOf("/");
        int indexOfLastDot = imagePath.lastIndexOf(".");
        String imageType = "image/" + imagePath.substring(indexOfLastDot);
        String imageId = imagePath.substring(indexOfSlash + 1, indexOfSlash + 36);
        image.setImageId(imageId);
        image.setImageType(imageType);
        image.setCreateTime(now.toString());
        image.setUrl(imagePath);
        image.setOssType(OssTypeConstant.aliOss);
        imageDao.insert(image);
        return imageId;
    }

}
