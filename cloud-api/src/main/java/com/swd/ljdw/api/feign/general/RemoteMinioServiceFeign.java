package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceUploadDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Minio服务feign调用
 * @author Eric
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteMinioServiceFeign.PATH)
public interface RemoteMinioServiceFeign {

    String PATH = "minio";

    /**
     * 判断桶是否存在
     * 返回 Boolean ：true 为存在  false 不存在
     * bucketName 桶名称
     * */
    @GetMapping(value = "/bucketExists")
    JsonResult<Boolean> bucketExists(@RequestParam("bucketName") String bucketName);

    /**
     * 创建 桶
     * 返回 Boolean ：true 为成功  false 失败
     * bucketName 桶名称
     * */
    @GetMapping(value = "/createBucket")
    JsonResult<Boolean> createBuck(@RequestParam("bucketName") String bucketName);
    /**
     * 设置文件夹生命周期
     * 返回 Boolean ：true 为成功  false 失败
     * bucketName 桶名称
     * count 天数
     * filePath 文件夹路径
     * */
    @PostMapping(value = "/setFileLifeCycle")
    JsonResult<Boolean> makeBucket(@RequestParam("bucketName") String bucketName,@RequestParam("count") Integer count,@RequestParam("filePath") String filePath);
    /**
     * 上传文件
     * 返回 Boolean ：true 为成功  false 失败
     * fileData 文件数据
     * bucketName 桶名称
     * fileName 文件名
     * */
    @PostMapping(value = "/uploadFile")
    JsonResult<Boolean> putObject(@RequestBody RemoteVoiceUploadDto remoteVoiceUploadDto);
    /**
     * 创建文件夹
     * 返回 Boolean ：true 为成功  false 失败
     * 请求参数
     * bucketName 桶名称
     * folder 文件夹名称
     * */
    @GetMapping(value = "/createFolder")
    JsonResult<Boolean> createFolder(@RequestParam("bucketName") String bucketName,@RequestParam("folder") String folder);
    /**
     * 合并文件
     * 返回 Boolean ：true 为成功  false 失败
     * bucketName 桶名称
     * folder 文件夹名称
     * fileName 合并后的文件名
     * delete 是否删除合并前的分片文件
     * */
    @GetMapping(value = "/composeFiles")
    JsonResult<Boolean> composeFiles(@RequestParam("bucketName") String bucketName,@RequestParam("folder") String folder,@RequestParam("fileName") String fileName,@RequestParam("delete") boolean delete);
    /**
     * 请求：
     * bucketName 桶名称
     * fileName 文件名
     *
     * 返回：
     * 成功： 合成后的文件路径
     * 失败： null
     * */
    @GetMapping(value = "/getObjectUrl")
    JsonResult<String> getObjectUrl(@RequestParam("fileName") String fileName,@RequestParam("bucketName") String bucketName);

    @GetMapping(value = "/getObjectByte")
    JsonResult<byte[]> getObjectByte(@RequestParam("fileName") String fileName,@RequestParam("bucketName") String bucketName);

    /**
     * 请求：
     * bucketName 桶名称
     * mediaFileEntityList 需要合成的文件列表
     * zipFileName 合成zip压缩包的文件名
     * delete 是否删除 true 是  false 否
     * 返回：
     * 成功： 合成后的文件路径
     * 失败： null
     * */
    @GetMapping(value = "/composeToZip")
    JsonResult<String> composeToZip(@RequestParam("bucketName") String bucketName,@RequestParam("mediaFileEntityList") List<String> mediaFileEntityList,@RequestParam("zipFileName") String zipFileName,@RequestParam("delete") Boolean delete);

    @DeleteMapping("/deleteObject")
    JsonResult<Void> deleteObject(@RequestParam("fileName") String fileName,@RequestParam("bucketName") String bucketName);
}
