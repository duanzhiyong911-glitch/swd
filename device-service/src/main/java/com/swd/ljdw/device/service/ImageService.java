package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.general.DeviceImageDTO;

import java.util.List;

/**
 * @author zcone
 */
public interface ImageService {


    String getUrlByImageId(String imageId);

    /**
     * 添加图片和绑定设备
     * @param deviceId
     * @param imagePath
     * @param type
     * @return
     */
    String addImageAndBoundDevice(Long deviceId, String imagePath, Integer type, String nowTime);

    String getUrl(String imgeUrl);
    /**
     * 根据图片Id列表获取图片地址
     * @param imageIds
     * @return
     */
    List<DeviceImageDTO> getDeviceImageUrlByImageIds (List<String> imageIds);
}
