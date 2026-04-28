package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.general.DeviceImageDTO;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteImageService.PATH)
public interface RemoteImageService {
    String PATH = "/image";

    @GetMapping("/getUrlByImageId")
    JsonResult<String> getUrlByImageId(@RequestParam("imageId") String imageId);

    @PostMapping("/selectUnionUserImageLatest")
    JsonResult<List<String>> selectUnionUserImageLatest(@RequestBody List<String> imageIds);

    @GetMapping("/addImageAndBoundDevice")
    JsonResult<String> addImageAndBoundDevice(@RequestParam("deviceId") Long deviceId,@RequestParam("imagePath") String imagePath,@RequestParam("type") Integer type,@RequestParam("nowTime") String nowTime);

    @GetMapping("/getUrl")
    JsonResult<String> getUrl(@RequestParam("imgeUrl")String imgeUrl);
    /**
     * 根据图片ID列表获取设备图片URL列表
     * @param imageIds 图片ID列表
     * @return 设备图片URL列表
     */
    @PostMapping("/getDeviceImageUrlByImageIds")
    JsonResult<List<DeviceImageDTO>> getDeviceImageUrlByImageIds (@RequestBody List<String> imageIds);
}
