package com.swd.ljdw.general.controller;

import com.swd.ljdw.api.feign.general.RemoteImageService;
import com.swd.ljdw.api.pojo.general.DeviceImageDTO;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.MinIoConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.minio.MinIoCommon;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.ImageCommonService;
import com.swd.ljdw.general.service.ImageService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.StringJoiner;

/**
 * @author zcone
 */
@Api(tags = "图片")
@RestController
@RequestMapping(RemoteImageService.PATH)
@Slf4j
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ImageController implements RemoteImageService {

    @Autowired
    private ImageService imageService;

    @Autowired
    private ImageCommonService imageCommonService;

    @PostMapping("/pri_upload")
    public JsonResult priUpload(@RequestParam("file") MultipartFile file) {
        String url = null;
        TokenUser user = UserContextHolder.getCurrentUser().get();
        MinIoCommon.checkImageFileIllage(file, 3, "M", null);
        String tempFileName = file.getOriginalFilename();
        String suffix = tempFileName.substring(tempFileName.lastIndexOf(".") + 1);
        String fileName = MinIoCommon.getFileName(user.getUserId().toString(), suffix);
        StringJoiner objectName = new StringJoiner("/")
                .add(MinIoConstant.IMAGES)
                .add(DateTimeUtil.getYYMM(DateTimeUtil.getNowTime()))
                .add(fileName);
        try {
//            ObjectWriteResponse response = MinIoUtils.putObject(MinIoUtils.PRIVATE_BUCKET, file, objectName.toString(), file.getContentType());
//            url = new StringJoiner("/").add(MinIoUtils.PRIVATE_URL).add("file/attach.do?filename=" + response.object()).toString();
            url = AliOSSUtil.upload(file, objectName.toString());
        } catch (Exception e) {
            log.error("priUpload 上传发生错误: {}！", e);
        }
        return JsonResponseUtil.succ(url);
    }

    /***
     * 公用的图片上传
     * @param file
     * @return
     * @author: saiuna 可采用 {}用接口变量来整成一个方法---emmmm再说吧
     * @Date: 2020/12/10  14:48
     */
    @PostMapping("/pub_upload")
    public JsonResult upload(@RequestParam("file") MultipartFile file) {
        String url = null;
        TokenUser user = UserContextHolder.getCurrentUser().get();
        MinIoCommon.checkImageFileIllage(file, 3, "M", null);

        String tempFileName = file.getOriginalFilename();
        String suffix = tempFileName.substring(tempFileName.lastIndexOf(".") + 1);
        String fileName = MinIoCommon.getFileName(user.getUserId().toString(), suffix);
        StringJoiner objectName = new StringJoiner("/")
                .add(MinIoConstant.IMAGES)
                .add(DateTimeUtil.getYYMM(DateTimeUtil.getNowTime()))
                .add(fileName);

//        return new StringJoiner("/").add(PUBLIC_URL).add(bucketName).add(objectName).toString();
        try {
            url = AliOSSUtil.upload(file, objectName.toString());
//            ObjectWriteResponse writeResponse = MinIoUtils.putObject(file, objectName.toString(), file.getContentType());
//            url = MinIoUtils.getPublicUrl(writeResponse);
        } catch (Exception e) {
            log.error("upload 上传发生错误: {}！", objectName, e);
        }
        return JsonResponseUtil.succ(url);
    }

    @Override
    @GetMapping("/getUrlByImageId")
    public JsonResult<String> getUrlByImageId(@RequestParam("imageId") String imageId) {
        return JsonResponseUtil.succ(imageService.getUrlByImageId(imageId));
    }

    @PostMapping("/getDeviceImageUrlByImageIds")
    @Override
    public JsonResult<List<DeviceImageDTO>> getDeviceImageUrlByImageIds (@RequestBody List<String> imageIds) {

        return JsonResponseUtil.succ(imageService.getDeviceImageUrlByImageIds(imageIds));
    }

    @Override
    @GetMapping("/getUrl")
    public JsonResult<String> getUrl(@RequestParam("imgeUrl")String imgeUrl) {
        return JsonResponseUtil.succ(imageCommonService.getUrl(imgeUrl));
    }



    @Override
    @PostMapping("/selectUnionUserImageLatest")
    public JsonResult<List<String>> selectUnionUserImageLatest(@RequestBody List<String> imageIds) {
        return JsonResponseUtil.succ(imageService.selectUnionUserImageLatest(imageIds));
    }

    @Override
    @GetMapping("/addImageAndBoundDevice")
    public JsonResult<String> addImageAndBoundDevice(@RequestParam("deviceId") Long deviceId,
                                                      @RequestParam("imagePath") String imagePath,
                                                      @RequestParam("type") Integer type,
                                                     @RequestParam("nowTime") String nowTime) {
        return JsonResponseUtil.succ(imageService.addImageAndBoundDevice(deviceId, imagePath, type, nowTime));
    }

}
