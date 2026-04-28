package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.general.RemoteImageService;
import com.swd.ljdw.api.pojo.general.DeviceImageDTO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ImageServiceImpl implements ImageService {

    @Autowired
    private RemoteImageService remoteImageService;

    @Override
    public String getUrlByImageId(String imageId) {
        JsonResult<String> jsonResult = remoteImageService.getUrlByImageId(imageId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public String addImageAndBoundDevice(Long deviceId, String imagePath, Integer type, String nowTime) {
        JsonResult<String> jsonResult = remoteImageService.addImageAndBoundDevice(deviceId, imagePath, type, nowTime);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public  String getUrl(String imgeUrl) {
        JsonResult<String> jsonResult = remoteImageService.getUrl(imgeUrl);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<DeviceImageDTO> getDeviceImageUrlByImageIds (List<String> imageIds) {

        JsonResult<List<DeviceImageDTO>> jsonResult = remoteImageService.getDeviceImageUrlByImageIds(imageIds);
        return Optional.ofNullable(jsonResult)
                       .map(JsonResult::getData)
                       .orElse(null);
    }

}
