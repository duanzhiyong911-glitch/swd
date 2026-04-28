package com.swd.ljdw.general.service;

import com.swd.ljdw.api.pojo.general.DeviceImageDTO;

import java.util.List;

/**
 * @author zcone
 */
public interface ImageService {

    /**
     * 根据id查询url
     * @param imageId 图片id
     * @return url
     */
    String getUrlByImageId(String imageId);

    List<String> selectUnionUserImageLatest(List<String> imageIds);

    /**
     * 根据id查询url
     * @param deviceId carId
     * @return url
     */
    String addImageAndBoundDevice(Long deviceId, String imagePath, Integer type, String nowTime);
    
    String insertImage(String imagePath);

     /**
      * 根据图片Id列表获取图片地址
      * @param imageIds
      * @return
      */
    List<DeviceImageDTO> getDeviceImageUrlByImageIds (List<String> imageIds);
}
