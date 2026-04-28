package com.swd.ljdw.multimedia.util;


import cn.hutool.core.util.URLUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Component
/**
 * 阿里云oss工具类
 * 为了避免OSS链接出现 connection pool shutdown错误，不要在类中创建了OSSClient对象 ，因为这样做的话所有方法共用此实例对象，在前端很短的时间内连续提交，造成异常错误。应该将OSSClient对象在方法中创建。
 */
public class AliOSSUtil {
    private static  String endpoint = "";
    private static  String accessKeyId = "";
    private static  String accessKeySecret = "";
    private static  String bucketName = "";

    private static String accessEndpoint = "";

    public static String MERGE_VOICE = "mergeVoice";

    @Value("${oss.endpoint}")
    public void setEndPoint(String endPoint) {
        endpoint = endPoint;
    }


    @Value("${oss.accessKeyId}")
    public void setAccessKeyId(String accessKeyIdValue) {
        accessKeyId = accessKeyIdValue;
    }


    @Value("${oss.accessKeySecret}")
    public void setAccessKeySecret(String accessKeySecretValue) {
        accessKeySecret = accessKeySecretValue;
    }


    @Value("${oss.bucketName}")
    public void setBucketName(String bucketNameValue) {
        bucketName = bucketNameValue;
    }

    @Value("${oss.accessEndpoint}")
    public void setaccessEndpoint(String accessEndpointValue) {
        accessEndpoint = accessEndpointValue;
    }




    public static String VOICE = "voice";
    public static String PICTURE = "picture";
    public static String ATTACH = "attach";
    public static String TASK = "task";
    public static String EXPORT = "export";

    public static final String SLASH = "/";
    
    /**
     * 将文件上传到阿里OSS，会把源文件名加个时间戳
     *
     * @param inputStream     本地文件流
     * @param aimFilePathName 在阿里OSS中保存的可以包含路径的文件名
     * @return 返回上传后文件的访问路径
     */
    public static String upload(InputStream inputStream, String aimFilePathName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            if (aimFilePathName.startsWith("/")) {
                aimFilePathName = aimFilePathName.substring(1);
            }

            // 如果需要上传时设置存储类型与访问权限，请参考以下示例代码。
            ObjectMetadata metadata = new ObjectMetadata();
            int indexOfLastDot = aimFilePathName.lastIndexOf(".");
            String suffix = aimFilePathName.substring(indexOfLastDot);
            metadata.setContentType(getContentType(suffix));

            //避免文件覆盖
            aimFilePathName = aimFilePathName.substring(0, indexOfLastDot) + System.currentTimeMillis() + suffix;
            return getUrl(aimFilePathName, ossClient, inputStream, metadata, null,aimFilePathName);
        } catch (Exception e) {
            log.error("上传文件异常", e);
            throw new BaseException(SourceErrorType.SERVICE);
        } finally {
            // 关闭ossClient
            ossClient.shutdown();
        }

    }

    /**
     * 实现上传头像到OSS，源文件名不变
     *
     * @param multipartFile
     * @return
     */
    public static String upload(MultipartFile multipartFile, String fileName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            // 获取上传的文件的输入流
            InputStream inputStream = multipartFile.getInputStream();

            // 如果需要上传时设置存储类型与访问权限
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(getContentType(fileName.substring(fileName.lastIndexOf("."))));

            //兼容处理下传入的文件fileName
            if (fileName.startsWith("/")) {
                fileName = fileName.substring(1);
            }

           return getUrl(fileName, ossClient, inputStream, metadata, null,fileName);
        } catch (Exception e) {
            log.error("上传文件异常", e);
            throw new BaseException(SourceErrorType.SERVICE);
        } finally {
            // 关闭ossClient
            ossClient.shutdown();

        }

    }

    /**
     * 将文件上传到阿里OSS，会把源文件名加个时间戳
     *
     * @param sourceFilePathName 本地文件流
     * @param aimFilePathName    在阿里OSS中保存的可以包含路径的文件名
     * @return 返回上传后文件的访问路径
     */
    public static String upload(String sourceFilePathName, String aimFilePathName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            FileInputStream is = new FileInputStream(sourceFilePathName);

            if (aimFilePathName.startsWith("/")) {
                aimFilePathName = aimFilePathName.substring(1);
            }

            // 设置存储类型与访问权限
            ObjectMetadata metadata = new ObjectMetadata();
            int indexOfLastDot = aimFilePathName.lastIndexOf(".");
            String suffix = aimFilePathName.substring(indexOfLastDot);
            metadata.setContentType(getContentType(suffix));

            //避免文件覆盖,加了个时间戳后缀
            aimFilePathName = aimFilePathName.substring(0, indexOfLastDot) + System.currentTimeMillis() + suffix;

            return getUrl(aimFilePathName, ossClient, null, metadata, is,aimFilePathName);
        } catch (Exception e) {
            log.error("上传文件异常", e);
            throw new RuntimeException("上传文件异常");
        } finally {
            // 关闭ossClient
            ossClient.shutdown();
        }

    }


    //获取inputStream的URL
    private static String getUrl(String fileName, OSS ossClient, InputStream inputStream, ObjectMetadata metadata, FileInputStream fileInputStream,String fileUrl) {
        PutObjectRequest putObjectRequest;
        if (inputStream != null) {
            // 上传文件到OSS时需要指定包含文件后缀在内的完整路径，例如abc/efg/123.jpg。
            putObjectRequest = new PutObjectRequest(bucketName, fileName, inputStream);
        } else {
            putObjectRequest = new PutObjectRequest(bucketName, fileName, fileInputStream);
        }

        putObjectRequest.setMetadata(metadata);
        ossClient.putObject(putObjectRequest);
        //文件访问路径
//        Date expiration = new Date(System.currentTimeMillis() + 3600L * 1000 * 24 * 365 * 100);
//        String url = ossClient.generatePresignedUrl(bucketName, fileName, expiration).toString();
//        if (url != null){
//            //替换公网url
//            String replaceAll = url.replaceAll(endpoint, accessEndpoint);
//            String[] split = replaceAll.split("\\?");
//            return split[0];
//        }

        if (fileUrl != null){
            return accessEndpoint + fileUrl;
        }

        return "";
    }


    /**
     * 返回contentType
     *
     * @return
     */
    private static String getContentType(String FileNameExtension) {
        if (FileNameExtension.equalsIgnoreCase(".bmp")) {
            return "image/bmp";
        }
        if (FileNameExtension.equalsIgnoreCase(".gif")) {
            return "image/gif";
        }
        if (FileNameExtension.equalsIgnoreCase(".html")) {
            return "text/html";
        }
        if (FileNameExtension.equalsIgnoreCase(".txt")) {
            return "text/plain";
        }
        if (FileNameExtension.equalsIgnoreCase(".mp4")) {
            return "video/mp4";
        }
        if (FileNameExtension.equalsIgnoreCase(".mp3")) {
            return "audio/mpeg";
        }
        if (FileNameExtension.equalsIgnoreCase(".jpg")
                || FileNameExtension.equalsIgnoreCase(".png")
                || FileNameExtension.equalsIgnoreCase(".jpeg")) {
            return "image/jpeg";
        }
        return "application/octet-stream";
    }


    /**
     * 列举 指定路径下所有的文件的文件名
     * 如果要列出根路径下的所有文件，path= ""
     *
     * @param path
     * @return
     */
    public static List<String> listFileName(String path) {
        List<String> res = new ArrayList<>();
        // 构造ListObjectsRequest请求。
        ListObjectsRequest listObjectsRequest = new ListObjectsRequest(bucketName);

        // 设置prefix参数来获取fun目录下的所有文件。
        listObjectsRequest.setPrefix(path);

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        // 列出文件。
        ObjectListing listing = ossClient.listObjects(listObjectsRequest);
        // 遍历所有文件
        for (OSSObjectSummary objectSummary : listing.getObjectSummaries()) {
            System.out.println(objectSummary.getKey());
        }
        // 关闭OSSClient。
        ossClient.shutdown();
        return res;
    }

    /**
     * 列举文件下所有的文件url信息
     */
    public static List<String> listFileUrl(String path) {
        List<String> res = new ArrayList<>();

        // 构造ListObjectsRequest请求
        ListObjectsRequest listObjectsRequest = new ListObjectsRequest(bucketName);

        // 设置prefix参数来获取fun目录下的所有文件。
        listObjectsRequest.setPrefix(path);

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        // 列出文件。
        ObjectListing listing = ossClient.listObjects(listObjectsRequest);
        // 遍历所有文件。

        for (OSSObjectSummary objectSummary : listing.getObjectSummaries()) {
            //文件访问路径
            Date expiration = new Date(System.currentTimeMillis() + 3600L * 1000 * 24 * 365 * 100);
            URL url = ossClient.generatePresignedUrl(bucketName, objectSummary.getKey(), expiration);
            res.add(url.toString());
        }
        // 关闭OSSClient。
        ossClient.shutdown();
        return res;
    }

    /**
     * 判断文件是否存在
     *
     * @param objectName
     * @return
     */
    public static boolean isFileExist(String objectName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        boolean res = ossClient.doesObjectExist(bucketName, objectName);
        return res;
    }

    /**
     * 通过文件名下载文件
     *
     * @param objectName    要下载的文件名
     * @param localFileName 本地要创建的文件名
     */
    public static void downloadFile(String objectName, String localFileName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        // 下载OSS文件到本地文件。如果指定的本地文件存在会覆盖，不存在则新建。
        ObjectMetadata object = ossClient.getObject(new GetObjectRequest(bucketName, objectName), new File(localFileName));
        // 关闭OSSClient。
        ossClient.shutdown();
    }

    /**
     * 通过文件名下载文件
     *
     * @param objectName 要下载的文件名
     */
    public static InputStream downloadFile(String objectName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        // 下载OSS文件到本地文件。如果指定的本地文件存在会覆盖，不存在则新建。
        OSSObject object = ossClient.getObject(new GetObjectRequest(bucketName, objectName));

        // 关闭OSSClient。
        ossClient.shutdown();

        return object.getObjectContent();
    }



    /**
     * 通过文件名下载文件
     *
     * @param objectName 要下载的文件名
     */
    public static byte[] downloadFileToByte(String objectName) throws Exception{
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {

            // 下载OSS文件到本地文件。如果指定的本地文件存在会覆盖，不存在则新建。
            OSSObject object = ossClient.getObject(new GetObjectRequest(bucketName, objectName));

            InputStream ins = object.getObjectContent();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = ins.read(buffer)) > -1 ) {
                baos.write(buffer, 0, len);
            }
            baos.flush();
            return baos.toByteArray();
        }finally {
            // 关闭OSSClient。
            ossClient.shutdown();
        }


    }


    /**
     * 删除文件或目录
     *
     * @param objectName
     */
    public static void deleteFile(String objectName) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        ossClient.deleteObject(bucketName, objectName);
        ossClient.shutdown();
    }

    /**
     * 批量删除文件或目录
     *
     * @param keys
     */
    public static void deleteFiles(List<String> keys) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        // 删除文件。
        DeleteObjectsResult deleteObjectsResult = ossClient.deleteObjects(new DeleteObjectsRequest(bucketName).withKeys(keys));
        List<String> deletedObjects = deleteObjectsResult.getDeletedObjects();

        ossClient.shutdown();
    }

    /**
     * 创建文件夹
     *
     * @param folder
     * @return
     */
    public static String createFolder(String folder) {
        // 文件夹名
        final String keySuffixWithSlash = folder;
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        // 判断文件夹是否存在，不存在则创建
        if (!ossClient.doesObjectExist(bucketName, keySuffixWithSlash)) {
            // 创建文件夹
            ossClient.putObject(bucketName, keySuffixWithSlash, new ByteArrayInputStream(new byte[0]));
            // 得到文件夹名
            OSSObject object = ossClient.getObject(bucketName, keySuffixWithSlash);
            String fileDir = object.getKey();
            ossClient.shutdown();
            return fileDir;
        }

        return keySuffixWithSlash;
    }


    /**
     * 根据对象名称获取外网url
     * @param objectName 对象名称
     * @return 外网url
     */
    public static String getUrl(String objectName) {
        return URLUtil.completeUrl(accessEndpoint, objectName);
    }


    /**
     * 通过文件名下载文件多个文件
     * @param objectKeys
     * @param zipOutputStream
     * @throws IOException
     */
    public static void downloadAndZipFiles(List<String> objectKeys, ZipOutputStream zipOutputStream) {
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            for (String objectKey : objectKeys) {
                OSSObject ossObject = ossClient.getObject(bucketName, objectKey);
                try (InputStream inputStream = ossObject.getObjectContent()) {
                    ZipEntry zipEntry = new ZipEntry(objectKey);
                    zipOutputStream.putNextEntry(zipEntry);
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = inputStream.read(buffer)) > 0) {
                        zipOutputStream.write(buffer, 0, length);
                    }
                    zipOutputStream.closeEntry();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ossClient.shutdown();
        }
    }
}
