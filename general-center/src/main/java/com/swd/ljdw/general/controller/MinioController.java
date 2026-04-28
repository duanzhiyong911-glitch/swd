package com.swd.ljdw.general.controller;

import com.swd.ljdw.api.feign.general.RemoteMinioServiceFeign;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceUploadDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.minio.MinioUtils;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Api(tags = "Minio")
@RequestMapping(RemoteMinioServiceFeign.PATH)
public class MinioController implements RemoteMinioServiceFeign {

    @Autowired
    MinioUtils minioUtils;

    @Override
    @GetMapping(value = "/bucketExists")
    public JsonResult<Boolean> bucketExists(@RequestParam String bucketName){
        Boolean b = minioUtils.bucketExists(bucketName);
        return JsonResponseUtil.succ(b);
    }
    @Override
    @GetMapping(value = "/createBucket")
    public JsonResult<Boolean> createBuck(@RequestParam String bucketName){
        Boolean b = minioUtils.makeBucket(bucketName);
        return JsonResponseUtil.succ(b);
    }
    @Override
    @GetMapping(value = "/setFileLifeCycle")
    public JsonResult<Boolean> makeBucket(String bucketName,Integer count,String filePath){
        Boolean b = minioUtils.makeBucket(bucketName, count, filePath);
        return JsonResponseUtil.succ(b);
    }
    @Override
    @PostMapping(value = "/uploadFile")
    public JsonResult<Boolean> putObject(@RequestBody RemoteVoiceUploadDto remoteVoiceUploadDto){
        Boolean b = minioUtils.putObject(remoteVoiceUploadDto.getFileData(), remoteVoiceUploadDto.getBucketName(), remoteVoiceUploadDto.getFileName());
        return JsonResponseUtil.succ(b);
    }

    @Override
    @GetMapping(value = "/createFolder")
    public JsonResult<Boolean> createFolder(@RequestParam("bucketName") String bucketName, @RequestParam("folder") String folder){
        Boolean b = minioUtils.createFolder(bucketName, folder);
        return JsonResponseUtil.succ(b);
    }
    @Override
    @GetMapping(value = "/composeFiles")
    public JsonResult<Boolean> composeFiles(@RequestParam("bucketName") String bucketName,@RequestParam("folder") String folder,@RequestParam("fileName") String fileName,@RequestParam("delete") boolean delete){
        Boolean b = minioUtils.composeFiles(bucketName, folder, fileName, delete);
        return JsonResponseUtil.succ(b);
    }
    @Override
    @GetMapping(value = "/getObjectUrl")
    public JsonResult<String> getObjectUrl(@RequestParam("fileName") String fileName,@RequestParam("bucketName") String bucketName){
        String objectUrl = minioUtils.getObjectUrl(fileName, bucketName);
        return JsonResponseUtil.succ(objectUrl);
    }

    @GetMapping(value = "/getObjectByte")
    public JsonResult<byte[]> getObjectByte(String fileName,String bucketName){
        return JsonResponseUtil.succ( minioUtils.download(fileName, bucketName).getBody());
    }

    @Override
    @GetMapping(value = "/composeToZip")
    public JsonResult<String> composeToZip(@RequestParam("bucketName") String bucketName,@RequestParam("mediaFileEntityList") List<String> mediaFileEntityList,@RequestParam("zipFileName") String zipFileName,@RequestParam("delete") Boolean delete){
        return JsonResponseUtil.succ(minioUtils.composeToZip(bucketName,mediaFileEntityList,zipFileName,delete));
    }

    @Override
    public JsonResult<Void> deleteObject(String fileName, String bucketName) {
        minioUtils.deleteObject(fileName, bucketName);
        return JsonResponseUtil.succ();
    }
}
