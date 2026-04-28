package com.swd.ljdw.general.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.aliyun.oss.model.ObjectPermission;
import com.swd.ljdw.api.feign.general.RemoteOssService;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MinIoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.dto.req.UploadResponseDTO;
import com.swd.ljdw.general.minio.MinIoCommon;
import com.swd.ljdw.general.oss.AliOSSUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

/**
 * @author zcone
 */
@Slf4j
@Api(tags = "公共控制层")
@RestController
@RequestMapping(RemoteOssService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class OssController extends AbstractController implements RemoteOssService {

    @ApiOperation("上传图片到阿里云OSS")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "file", value = "图片文件"),
            @ApiImplicitParam(name = "type", value = "类型，如果为空，默认为0（image），1：用户头像（head)，2:宠物（pet），3:录音，其他待补充", type = "java.lang.Integer"),
            @ApiImplicitParam(name = "isPrivate", value = "是否设置成隐私类型（0.否 1.是），默认否", type = "java.lang.Integer")
    })
    @PostMapping("/upload")
    public JsonResult<UploadResponseDTO> upload(
                            @RequestParam("file") MultipartFile file,
                            @RequestParam(value = "type",required = false) Integer type,
                            @RequestParam(value = "isPrivate",required = false) Integer isPrivate){
        if(null == file){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (null == isPrivate){
            isPrivate = 0;
        }
        String typeString = getTypeString(type);
        String time = DateUtil.format(new Date(),"yyyyMMddHH");
        String originalFilename = file.getOriginalFilename();
        long snowflakeNextId = IdUtil.getSnowflakeNextId();
        String imagePath = "client/"+typeString+"/"+time+"/"+snowflakeNextId+originalFilename;
        String url ="";
        try{
            if (isPrivate == 1){
                // 隐私图片上传
                AliOSSUtil.uploadPrivateFile(file, imagePath);
                url = AliOSSUtil.getPresignedUrl(imagePath, 8, TimeUnit.HOURS);
            }else{
                // 普通图片上传
                AliOSSUtil.upload(file, imagePath);
                url = AliOSSUtil.getUrl(imagePath);
            }
        } catch (Exception e) {
            log.error("上传图片异常", e);
            throw new BaseException(SourceErrorType.SERVICE);
        }

        UploadResponseDTO dto = new UploadResponseDTO();
        dto.setFileName(originalFilename);
        dto.setObjectKey(imagePath);
        dto.setViewUrl(url);
        return JsonResponseUtil.succ(dto);
    }

    private String getTypeString(Integer type){
        if(type==null){
            type =0;
        }
        if(type == 0){
            return "image";
        }
        if(type == 1){
            return "head";
        }
        if(type == 2){
            return "pet";
        }
        if(type == 3){
            return "voice";
        }
        return "image";
    }

    @ApiOperation("获取图片链接，隐私图片临时链接8小时失效")
    @GetMapping("/getUrl")
    public JsonResult<String> getUrl(@RequestParam("imagePath") String imagePath) {
        // 图片路径解码
        String encodeUrl = null;
        try {
            encodeUrl = URLEncoder.encode(imagePath, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        if(!AliOSSUtil.isFileExist(imagePath)){
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 获取图片的权限
        String imagePermission = AliOSSUtil.getObjectPermission(imagePath);
        String url = "";
        if(ObjectPermission.Private.toString().equals(imagePermission)){
            // 隐私图片用未编码的路径获取临时链接，8小时失效
            url = AliOSSUtil.getPresignedUrl(imagePath, 8, TimeUnit.HOURS);
        }else {
            // 普通图片用编码后的路径获取链接
            url = AliOSSUtil.getUrl(encodeUrl);
        }
        return JsonResponseUtil.succ(url);
    }

    @Override
    @GetMapping("/listFileUrl")
    public JsonResult<List<String>> listFileUrl(@RequestParam("path") String path) {
        return JsonResponseUtil.succ(AliOSSUtil.listFileUrl(path));
    }

    @PostMapping("/image/pri_upload")
    public JsonResult priUpload(@RequestParam("file") MultipartFile file) {
        String url = null;
        TokenUser user = getTokenUser();

        MinIoCommon.checkImageFileIllage(file, 3, "M", user.getLang());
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
            log.error("上传发生错误！", e);
        }
        return JsonResponseUtil.succ(url);
    }

}
