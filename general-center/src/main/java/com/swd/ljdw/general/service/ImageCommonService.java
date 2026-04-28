package com.swd.ljdw.general.service;

import org.springframework.web.multipart.MultipartFile;

public interface ImageCommonService {
    /**
     * 上传图片到阿里云OSS
     * @param imageFile 图片文件
     * @return imagePath 图片路径
     */
    String upload(MultipartFile imageFile, Integer isPrivate);


    /**
     * 获取图片链接
     *
     * @param imagePath 图片路径
     * @return
     */
    String getUrl(String imagePath);
}
