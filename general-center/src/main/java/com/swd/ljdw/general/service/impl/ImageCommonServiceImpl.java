package com.swd.ljdw.general.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.aliyun.oss.model.ObjectPermission;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.ImageCommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ImageCommonServiceImpl implements ImageCommonService {

    @Override
    public String upload(MultipartFile imageFile, Integer isPrivate) {
        // 校验格式:bmp、jpg、jpeg、png、pdf
        String fileName = imageFile.getOriginalFilename();
        if (!ValidatorUtils.validateImageFormat(fileName) && !ValidatorUtils.validPdf(fileName)){
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }
        // 最大上传文件大小：5MB
        if (!ValidatorUtils.checkFileSize(imageFile.getSize(), 5, "M")) {
            throw new BaseException(DetailedErrorType.FILE_SIZE_ERROR);
        }
        // 获取原始文件名
        String originalFileName = imageFile.getOriginalFilename();
        // 图片名称链接转义
//        String encodeName = null;
//        try {
//            encodeName = URLEncoder.encode(originalFileName,"UTF-8");
//        } catch (UnsupportedEncodingException e) {
//            throw new RuntimeException(e);
//        }
        // 生成随机图片ID
        String imageId = UUID.randomUUID().toString();
        // 拼接图片路径
        String imagePath = "images/"+ DateUtil.format(new Date(), DatePattern.SIMPLE_MONTH_PATTERN)+"/"+imageId+"-"+originalFileName;
        // 编码后图片路径
//        String encodePath = "images/"+ DateUtil.format(new Date(), DatePattern.SIMPLE_MONTH_PATTERN)+"/"+imageId+"-"+encodeName;
        try{
            if (isPrivate == 1){
                // 隐私图片上传
                AliOSSUtil.uploadPrivateFile(imageFile, imagePath);
            }else{
                // 普通图片上传
                AliOSSUtil.upload(imageFile, imagePath);
            }
        } catch (Exception e) {
            log.error("上传图片异常", e);
            throw new BaseException(SourceErrorType.SERVICE);
        }
        // 返回图片路径
        return imagePath;
    }


    @Override
    public String getUrl(String imagePath){
        // 图片路径解码
        String encodeUrl = null;
        try {
            encodeUrl = URLEncoder.encode(imagePath, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        if(!AliOSSUtil.isFileExist(imagePath)){
            return "图片不存在";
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
        return url;
    }


}
