package com.swd.ljdw.user.minio;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.base.core.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import com.swd.ljdw.user.util.StringUtil;
import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.Bucket;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLDecoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * MinIO 存储服务 工具类
 *
 * @author: saiuna
 * @Date: 2020/12/10  12:07
 */
@Slf4j
@Component
public class MinIoUtils implements InitializingBean {

    private static MinioClient minioClient;
    public static final File dir = new File("E:\\qiuqin");

    public static String ENDPOINT = "";
    private static String ACCESS_KEY = "";
    private static String SECRET_KEY = "";

    /**
     * 公开的bucket
     */
    public static String PUBLIC_BUCKET = "";
    public static String PUBLIC_URL = "";

    /**
     * 私有bucket
     */
    public static String PRIVATE_BUCKET = "";
    public static String PRIVATE_URL = "";


    /**
     * 图片类型
     */
    public static final String CONTENT_TYPE_IMAGE = "image/jpeg";
    public static final String CONTENT_TYPE_EXCEL = "application/vnd.ns-excel";
    public static final String CONTENT_TYPE_ZIP = "application/x-zip-compressed";

    @Value("${minio.endpoint}")
    public void setEndPoint(String endPoint) {
        ENDPOINT = endPoint;
    }

    @Value("${minio.access_key}")
    public void setAccessKey(String accessKey) {
        ACCESS_KEY = accessKey;
    }

    @Value("${minio.secret_key}")
    public void setSecretKey(String secretKey) {
        SECRET_KEY = secretKey;
    }

    @Value("${minio.public_bucket}")
    public void setPublicBucket(String publicBucket) {
        PUBLIC_BUCKET = publicBucket;
    }

    @Value("${minio.public_url}")
    public void setPublicUrl(String publicUrl) {
        PUBLIC_URL = publicUrl;
    }

    @Value("${minio.private_bucket}")
    public void setPrivateBucket(String privateBucket) {
        PRIVATE_BUCKET = privateBucket;
    }

    @Value("${minio.private_url}")
    public void setPrivateUrl(String privateUrl) {
        PRIVATE_URL = privateUrl;
    }

    private static final String SEPARATOR = "/";

    @Override
    public void afterPropertiesSet() {
        try {
//            log.info("MinIO 存储服务初始化 --------------------------");
            minioClient = MinioClient.builder()
                    .endpoint(ENDPOINT, 9000, false)
                    .credentials(ACCESS_KEY, SECRET_KEY)
                    .build();
            //第一次检测即可
//            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(PUBLIC_BUCKET).build());
//            if (!exists) {
//                minioClient.makeBucket(MakeBucketArgs.builder().bucket(PUBLIC_BUCKET).build());
//            }
//            exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(PRIVATE_BUCKET).build());
//            if (!exists) {
//                minioClient.makeBucket(MakeBucketArgs.builder().bucket(PRIVATE_BUCKET).build());
//            }
            log.info("MinIO 存储服务初始化 SUCCESS --------------------------");
        } catch (Exception e) {
            log.error("MinIO 存储服务初始化异常 >>  {}", e);
        }

//        this.setBucketPolicy();
    }

//    /**
//     * 设置通用桶的策略 --此处针对ljdw，将其设置为公用桶  *
//     * @author: saiuna
//     * @Date: 2020/12/28  15:13
//     */
//    private void setBucketPolicy() {
//        try {
//            File jsonFile = ResourceUtils.getFile(MinIoUtils.class.getClassLoader().getResource("minio.json"));
//            String json = FileUtils.readFileToString(jsonFile);
//            if (StringUtil.isNotBlank(json)) {
//                minioClient.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(PUBLIC_BUCKET).config(json).build());
//                log.info("{} 的策略为：{}", PUBLIC_BUCKET, getBucketPolicy(PUBLIC_BUCKET));
//            }
//        } catch (Exception e1) {
//            log.error("MinIO 存储服务 设置公共桶策略异常 >>  {}", e1);
//        }
//    }



    /**
     * 获取公开资源url
     * @param response
     * @return
     */
    public static String getPublicUrl(ObjectWriteResponse response) {
        return new StringJoiner("/").add(PUBLIC_URL).add(response.bucket()).add(response.object()).toString();
    }

//    /**
//     * 获取私有链接url
//     * @author: saiuna
//     * @Date: 2020/12/17  10:31
//     */
//    public static String getApiUrl(ObjectWriteResponse response, ) {
//        return new StringJoiner("/").add(PRIVATE_BUCKET).add(response.bucket()).add(response.object()).toString();
//    }

    //---------------------------------------------操作存储桶---------------------------------------------

    /**
     * 初始化Bucket
     *
     * @throws Exception 异常
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    private static void createBucket() {
        try {
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(PUBLIC_BUCKET).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(PUBLIC_BUCKET).build());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 验证bucketName是否存在
     *
     * @return boolean true:存在
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static boolean bucketExists() {
        return bucketExists(PUBLIC_BUCKET);
    }

    /**
     * 验证bucketName是否存在
     * @author: saiuna
     * @Date: 2020/12/10  16:43
     */
    public static boolean bucketExists(String bucket) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 创建bucket
     *
     * @param bucketName bucket名称
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static void createBucket(String bucketName) {
        try {
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("链接MinIO或创建buucket 异常 === {}", e.getMessage());
        }
    }

    /**
     * 获取存储桶策略
     *
     * @param bucketName 存储桶名称
     * @return json
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static JSONObject getBucketPolicy(String bucketName) {
      String bucketPolicy = null;
      try {
        bucketPolicy = minioClient.getBucketPolicy(GetBucketPolicyArgs.builder().bucket(bucketName).build());
      } catch (Exception e) {
        e.printStackTrace();
      }
      return JSONObject.parseObject(bucketPolicy);
    }

    /**
     * 获取全部bucket
     * <p>
     * https://docs.minio.io/cn/java-client-api-reference.html#listBuckets
     *
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static List<Bucket> getAllBuckets()  {
      List<Bucket> buckets = new ArrayList<>();
      try {
        buckets =  minioClient.listBuckets();
      } catch (Exception e) {
        e.printStackTrace();
        log.error("获取全部bucket异常==={}", e);
      }
      return buckets;
    }

    /**
     * 根据bucketName获取信息
     *
     * @param bucketName bucket名称
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static Optional<Bucket> getBucket(String bucketName) {
        try {
            return minioClient.listBuckets().stream().filter(b -> b.name().equals(bucketName)).findFirst();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("获取bucketName 信息失败 === {}", e.getMessage());
        }
        return null;
    }

    /**
     * 根据bucketName删除信息
     *
     * @param bucketName bucket名称
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static void removeBucket (String bucketName) throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, InvalidBucketNameException, ErrorResponseException {
//        try {
//            minioClient.removeBucket(RemoveBucketArgs.builder().bucket(bucketName).build());
//        } catch (Exception e) {
//            e.printStackTrace();
//            log.error("删除bucketName信息异常 === {}", e.getMessage());
//        }
        minioClient.removeBucket(RemoveBucketArgs.builder().bucket(bucketName).build());
    }

    //--------------------------------------------操作文件对象---------------------------------------------

    /**
     * 判断文件是否存在
     *
     * @param bucketName 存储桶
     * @param objectName 对象
     * @return true：存在
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static boolean doesObjectExist(String bucketName, String objectName) {
        boolean exist = true;
        if (StringUtil.isBlank(bucketName)) {
          bucketName = PUBLIC_BUCKET;
        }
        try {
          minioClient.statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
          exist = false;
        }
        return exist;
    }

    /**
     * 判断文件夹是否存在
     *
     * @param bucketName 存储桶
     * @param objectName 文件夹名称（去掉/）
     * @return true：存在
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static boolean doesFolderExist(String bucketName, String objectName) {
        boolean exist = false;
        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder().bucket(bucketName).prefix(objectName).recursive(false).build());
            for (Result<Item> result : results) {
                Item item = result.get();
                if (item.isDir() && objectName.equals(item.objectName())) {
                    exist = true;
                }
            }
        } catch (Exception e) {
            exist = false;
        }
        return exist;
    }

    /**
     * 根据文件前置查询文件
     *
     * @param bucketName bucket名称
     * @param prefix     前缀
     * @param recursive  是否递归查询
     * @return MinioItem 列表
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static List<Item> getAllObjectsByPrefix(String bucketName, String prefix, boolean recursive) {
        List<Item> list = new ArrayList<>();
        Iterable<Result<Item>> objectsIterator = minioClient.listObjects(
                ListObjectsArgs.builder().bucket(bucketName).prefix(prefix).recursive(recursive).build());
        if (objectsIterator == null) {
            return list;
        }

        try {
            for (Result<Item> o : objectsIterator) {
                Item item = o.get();
                list.add(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 获取文件流
     *
     * @param bucketName bucket名称
     * @param objectName 文件名称
     * @return 二进制流
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static InputStream getObject(String bucketName, String objectName) {
        try {
            return minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
            log.error(bucketName + "中找不到改该文件:" + objectName, e);
        }
        return null;
    }

    public static InputStream getObject(String objectName) {
        if (StringUtil.isBlank(objectName)) {
            return null;
        }
        return getObject(PUBLIC_BUCKET, objectName);
    }

    /**
     * 断点下载
     *
     * @param bucketName bucket名称
     * @param objectName 文件名称
     * @param offset     起始字节的位置
     * @param length     要读取的长度
     * @return 流
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public InputStream getObject(String bucketName, String objectName, long offset, long length)
            throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, InvalidBucketNameException, ErrorResponseException {
        return minioClient.getObject(
                GetObjectArgs.builder().bucket(bucketName).object(objectName).offset(offset).length(length)
                        .build());
    }

    /**
     * 获取路径下文件列表
     *
     * @param bucketName bucket名称
     * @param prefix     文件名称
     * @param recursive  是否递归查找，如果是false,就模拟文件夹结构查找
     * @return 二进制流
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static Iterable<Result<Item>> listObjects(String bucketName, String prefix, boolean recursive) {
        return minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).prefix(prefix).recursive(recursive).build());
    }

    /**
     * 通过MultipartFile，上传文件
     *
     * @param bucketName 存储桶
     * @param file       文件
     * @param objectName 对象名
     * @return 文件地址
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static ObjectWriteResponse putObject(String bucketName, MultipartFile file, String objectName, String contentType) {
        if (StringUtil.isBlank(bucketName)) {
            bucketName = PUBLIC_BUCKET;
        }
        try (InputStream inputStream = file.getInputStream()) {
            return minioClient.putObject(
                    PutObjectArgs.builder().bucket(bucketName).object(objectName).contentType(contentType)
                            .stream(inputStream, inputStream.available(), -1)
                            .build());
            //            return new StringJoiner("/").add(PUBLIC_URL).add(bucketName).add(objectName).toString();

        } catch (Exception e) {
//      e.printStackTrace();
            log.error("上传MinIO文件失败 >>> {}", e.getMessage());
            throw new BaseException(AbbreviatedErrorType.UPLOAD_FILE_ERROR);
        }
    }

    public static ObjectWriteResponse putImage(MultipartFile file, String objectName) {
        return putObject(PUBLIC_BUCKET, file, objectName, CONTENT_TYPE_IMAGE);
    }

    /***
     * 默认桶 ljdw
     * @param file
     * @param objectName
     * @param contentType
     * @return
     * @author: saiuna
     * @Date: 2020/12/10  12:43
     */
    public static ObjectWriteResponse putObject(MultipartFile file, String objectName, String contentType) {
        return putObject(PUBLIC_BUCKET, file, objectName, contentType);
    }

    /**
     * 上传本地文件
     *
     * @param bucketName 存储桶
     * @param objectName 对象名称
     * @param fileName   本地文件路径
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static String putObject(String bucketName, String objectName,
                                   String fileName)
            throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, InvalidBucketNameException, ErrorResponseException {
        minioClient.uploadObject(
                UploadObjectArgs.builder()
                        .bucket(bucketName).object(objectName).filename(fileName).build());
        return new StringJoiner("/").add(PUBLIC_URL).add(bucketName).add(objectName).toString();
    }


    /**
     * 通过流上传文件
     *
     * @param bucketName  存储桶
     * @param objectName  文件对象
     * @param inputStream 文件流
     * @return file url
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static String putObject(String bucketName, String objectName, InputStream inputStream, String contentType) {
        if (StringUtil.isBlank(bucketName)) {
            bucketName = PUBLIC_BUCKET;
        }
        try {
            minioClient.putObject(
                    PutObjectArgs.builder().bucket(bucketName).object(objectName).contentType(contentType).stream(
                            inputStream, inputStream.available(), -1)
                            .build());
            return new StringJoiner("/").add(PUBLIC_URL).add(bucketName).add(objectName).toString();
        } catch (Exception e) {
            log.error("MioIO 流上传文件 失败 ====== {}", e.getMessage());
            throw new BaseException(AbbreviatedErrorType.UPLOAD_FILE_ERROR);
        }
    }

    /**
     * 创建文件夹或目录
     *
     * @param bucketName 存储桶
     * @param objectName 目录路径
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static ObjectWriteResponse putDirObject(String bucketName, String objectName) {

        try {
            return minioClient.putObject(
                    PutObjectArgs.builder().bucket(bucketName).object(objectName).stream(
                            new ByteArrayInputStream(new byte[]{}), 0, -1)
                            .build());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取文件信息, 如果抛出异常则说明文件不存在
     *
     * @param bucketName bucket名称
     * @param objectName 文件名称
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static ObjectStat statObject(String bucketName, String objectName)
            throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, NoSuchAlgorithmException, ServerException, InternalException, XmlParserException, InvalidBucketNameException, ErrorResponseException {
        return minioClient
                .statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
    }

    /**
     * 拷贝文件
     *
     * @param bucketName    bucket名称
     * @param objectName    文件名称
     * @param srcBucketName 目标bucket名称
     * @param srcObjectName 目标文件名称
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static ObjectWriteResponse copyObject(String bucketName, String objectName, String srcBucketName, String srcObjectName) {
      try {
        return minioClient.copyObject(
                CopyObjectArgs.builder()
                        .source(CopySource.builder().bucket(bucketName).object(objectName).build())
                        .bucket(srcBucketName)
                        .object(srcObjectName)
                        .build());
      } catch (Exception e) {
        e.printStackTrace();
      }
      return null;
    }


    /**
     * 删除默bucket 下的文件
     *
     * @author: saiuna
     * @Date: 2020/12/10  12:08
     */
    public static void removeObject(String objectName) {
        removeObject(PUBLIC_BUCKET, objectName);
    }

    /**
     * 删除文件
     *
     * @param bucketName bucket名称
     * @param objectName 文件名称
     * @author: saiuna
     * @Date: 2020/12/10  12:05
     */
    public static void removeObject(String bucketName, String objectName) {
        try {
            List<DeleteObject> objects = new LinkedList<>();
//            minioClient.removeObjects(RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
            log.error("删除bucket = {} 下的 {} 失败！error:{}", bucketName, objectName, e);
        }
    }

    /**
     * 批量删除文件
     *
     * @param bucketName bucket
     * @param keys       需要删除的文件列表
     * @return
     * @author: saiuna
     * @Date: 2020/12/10  13:35
     */
    public static void removeObjects(String bucketName, List<String> keys) {
//         try {
//             keys.forEach(s -> removeObject(bucketName, s));
//         } catch (Exception e) {
//             log.error("oss 批量删除失败", e);
//        }
        List<DeleteObject> objects = keys.stream().map(s -> new DeleteObject(s)).collect(Collectors.toList());
        try {
            Iterable<Result<DeleteError>> results =
                    minioClient.removeObjects(RemoveObjectsArgs.builder().bucket(bucketName).objects(objects).build());
            for (Result<DeleteError> result : results) {
                DeleteError error = result.get();
                System.out.println(
                        "Error in deleting object " + error.objectName() + "; " + error.message());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


//  ---------------------------------------------操作Presigned---------------------------------------------

    /**
     * 获取文件外链
     *
     * @param bucketName bucket名称
     * @param objectName 文件名称
     * @param expires    过期时间 <=7 秒级
     * @return url
     * @author: saiuna
     * @Date: 2020/12/10  13:35
     */
    public static String getPresignedObjectUrl(String bucketName, String objectName,
                                               Integer expires)
            throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, InvalidExpiresRangeException, ServerException, InternalException, NoSuchAlgorithmException, XmlParserException, InvalidBucketNameException, ErrorResponseException {
        return minioClient.presignedGetObject(bucketName, objectName, expires);
    }

    /**
     * 给presigned URL设置策略
     *
     * @param bucketName 存储桶
     * @param objectName 对象名
     * @param expires    过期策略
     * @return map
     * @author: saiuna
     * @Date: 2020/12/10  13:35
     */
    public static Map<String, String> presignedGetObject(String bucketName, String objectName,
                                                         Integer expires)
            throws IOException, InvalidKeyException, InvalidResponseException, InsufficientDataException, InvalidExpiresRangeException, ServerException, InternalException, NoSuchAlgorithmException, XmlParserException, InvalidBucketNameException, ErrorResponseException {
        PostPolicy policy = new PostPolicy(bucketName, objectName,
                ZonedDateTime.now().plusDays(7));
        policy.setContentType("image/png");
        return minioClient.presignedPostPolicy(policy);
    }


    /**
     * 将URLDecoder编码转成UTF8
     * @param str
     * @return
     * @throws UnsupportedEncodingException
     * @author: saiuna
     * @Date: 2020/12/10  13:35
     */
    public static String getUtf8ByURLDecoder(String str) throws UnsupportedEncodingException {
        String url = str.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
        return URLDecoder.decode(url, "UTF-8");
    }

    public static void main(String[] args) {
//        System.out.println(ENDPOINT);
    }
}