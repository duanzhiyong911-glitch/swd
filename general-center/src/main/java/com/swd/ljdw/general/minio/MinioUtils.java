package com.swd.ljdw.general.minio;

import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import io.minio.messages.*;
import jodd.io.FastByteArrayOutputStream;
import jodd.util.StringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class MinioUtils {
    @Autowired
    private MinioClientTemplate minioClientTemplate;
    @Autowired
    private MinioConfig minioConfig;
    @Autowired
    private MinioProperties minioProperties;

    private static String foler_end_tag = "/";
    /**
     * 检查存储桶是否存在
     *
     * @param bucketName 存储桶名称
     * @return
     */
    @SneakyThrows
    public Boolean bucketExists(String bucketName) {
        BucketExistsArgs args = BucketExistsArgs.builder().bucket(bucketName).build();
        return minioClientTemplate.bucketExists(args);
    }

    /**
     * 创建存储桶
     *
     * @param bucketName 存储桶名称
     */
    @SneakyThrows
    public Boolean makeBucket(String bucketName) {
        if (!bucketExists(bucketName)) {
            MakeBucketArgs args = MakeBucketArgs.builder().bucket(bucketName).build();
            minioClientTemplate.makeBucket(args);
            File jsonFile = ResourceUtils.getFile(MinioUtils.class.getClassLoader().getResource("minio.json"));
            String json = FileUtils.readFileToString(jsonFile);
            if (StringUtil.isNotBlank(json)){
                minioClientTemplate.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(bucketName).config(json).build());
            }
            return true;
        }
        return false;
    }

    /**
     * 设置文件夹的生命周期
     *
     * @param bucketName 存储桶名称
     */
    @SneakyThrows
    public Boolean makeBucket(String bucketName,Integer count,String filePath) {
        if (!bucketExists(bucketName)) {
            MakeBucketArgs args = MakeBucketArgs.builder().bucket(bucketName).build();
            minioClientTemplate.makeBucket(args);
            if (count != null){
                LifecycleConfiguration lifecycleConfiguration = lifecycleConfiguration(count,filePath,bucketName);
                if (lifecycleConfiguration == null){

                }
                minioClientTemplate.setBucketLifecycle(SetBucketLifecycleArgs.builder()
                        .bucket(bucketName)
                        .config(lifecycleConfiguration)
                        .build());
            }
            return true;
        }
        if (count != null){
            LifecycleConfiguration lifecycleConfiguration = lifecycleConfiguration(count,filePath,bucketName);
            minioClientTemplate.setBucketLifecycle(SetBucketLifecycleArgs.builder()
                    .bucket(bucketName)
                    .config(lifecycleConfiguration)
                    .build());
        }
        return true;
    }

    /**
     * description: 上传文件
     *
     * @param multipartFile
     * @return: java.lang.String

     */
    public List<String> putObject(MultipartFile[] multipartFile,String bucketName) {
        List<String> names = new ArrayList<>(multipartFile.length);
        for (MultipartFile file : multipartFile) {
            String fileName = file.getOriginalFilename();
            String[] split = fileName.split("\\.");
            if (split.length > 1) {
                fileName = split[0] + "_" + System.currentTimeMillis() + "." + split[1];
            } else {
                fileName = fileName + System.currentTimeMillis();
            }
            InputStream in = null;
            try {
                in = file.getInputStream();
                minioClientTemplate.putObject(PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .stream(in, in.available(), -1)
                        .contentType(file.getContentType())
                        .build()
                );
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
            names.add(fileName);
        }
        return names;
    }

    /**
     * 文件上传
     * @param file 文件
     * @return Boolean
     */
    public Boolean putObject(MultipartFile file,String bucketName) {
        try {
            PutObjectArgs objectArgs = PutObjectArgs.builder().bucket(bucketName).object(file.getOriginalFilename())
                    .stream(file.getInputStream(),file.getSize(),-1).contentType(file.getContentType()).build();
            //文件名称相同会覆盖
            minioClientTemplate.putObject(objectArgs);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    /**
     *  创建文件夹
     * @param bucketName
     * @param folder 比如 gen/tmp/
     */
    @SneakyThrows
    public Boolean createFolder(String bucketName,String folder){
        try{
            if(StringUtils.isNotEmpty(folder) && !folder.endsWith(foler_end_tag)){
                folder = folder+foler_end_tag;
            }
            minioClientTemplate.putObject(
                    PutObjectArgs.builder().bucket(bucketName).object(folder).stream(
                            new ByteArrayInputStream(new byte[] {}), 0, -1)
                            .build());
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }

    }



    public Boolean putObject(byte[] fileData,String bucketName,String fileName){
        try{
            InputStream in = new ByteArrayInputStream(fileData);
            PutObjectArgs objectArgs = PutObjectArgs.builder().bucket(bucketName).object(fileName)
                    .stream(in,fileData.length,-1).build();
            //文件名称相同会覆盖
            minioClientTemplate.putObject(objectArgs);
            return true;
        }catch (Exception e){
           log.error("putObject byte error,bucketName:"+bucketName+",fileName:"+fileName, e);
           return false;
        }

    }

    /**
     * 合并bucketName文件夹下所有文件
     */
    @SneakyThrows
    public Boolean composeFiles(String bucketName,String folder,String fileName,boolean delete){
        try{
            ListObjectsArgs.Builder args =ListObjectsArgs.builder().bucket(bucketName).recursive(true);
            if(StringUtils.isNotEmpty(folder)){
                args.prefix(folder);
            }

            Iterable<Result<Item>> rs = minioClientTemplate.listObjects(args.build());

            List<ComposeSource> sourceObjectList = new ArrayList<ComposeSource>();
            for (Result<Item> item: rs){
                if(item.get().isDir() || item.get().objectName().endsWith("/")) continue;
                sourceObjectList.add(ComposeSource.builder().bucket(bucketName).object(item.get().objectName()).build());
            }

            //文件名排序,升序
            Collections.sort(sourceObjectList, new Comparator<ComposeSource>() {
                @Override
                public int compare(ComposeSource o1, ComposeSource o2) {
                    return o1.object().compareTo(o2.object());
                }
            });
            minioClientTemplate.composeObject(
                    ComposeObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .sources(sourceObjectList)
                            .build());
            //是否删除文件
            if(delete){
                long l = System.currentTimeMillis();
                log.info("开始:"+l);
                List<String> objs = sourceObjectList.stream().map(ComposeSource::object).collect(Collectors.toList());
                Iterable<Result<DeleteError>> results = removeObject(objs, bucketName);
                long l1 = System.currentTimeMillis();
                log.info("结束："+l1);
                log.info("时间差：{}",l1 - l);
            }
            return true;
        }catch (Exception e){
            log.error("------------composeFiles Exception-{}", e);
            return false;
        }

    }


    /**
     * 删除对象
     * @param objs
     * @param bucketName
     * @return
     */
    private Iterable<Result<DeleteError>> removeObject(List<String>objs,String bucketName) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        List<DeleteObject> objects = new LinkedList<>();
        for(String obj : objs){
            objects.add(new DeleteObject(obj));
        }
        Iterable<Result<DeleteError>> results =
                minioClientTemplate.removeObjects(
                        RemoveObjectsArgs.builder().bucket(bucketName).objects(objects).build());
        // Handle delete errors if any
        for (Result<DeleteError> result : results) {
            DeleteError error = result.get();
            log.error("Error in deleting object " + error.objectName() + "; " + error.message());
        }
        return results;
    }


    /**
     * 上传本地文件
     * @param bucketName
     * @param fileName
     * @param path
     * @param contentType
     */
    @SneakyThrows
    public void uploadObject(String bucketName,String fileName,String path,String contentType){
        minioClientTemplate.uploadObject(
                UploadObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .filename(path)
//                        .contentType(contentType)
                        .build());
    }

    /**
     * 获取文件外链
     * @param fileName
     * @return
     */
    public String getObjectUrl(String fileName,String bucketName){
        // 查看文件地址
        GetPresignedObjectUrlArgs build = GetPresignedObjectUrlArgs.builder()
                                                                .bucket(bucketName)
                                                                .object(fileName)
                                                                .method(Method.GET)
                                                                .expiry(6, TimeUnit.DAYS)
                                                                .build();
        try {
            String url = minioClientTemplate.getPresignedObjectUrl(build);
            String splitUrl = url.split("\\?")[0];
            String[] splitDomain = splitUrl.split(bucketName);
            //切割  并附上指定域名
            return minioProperties.getDomain() + bucketName + splitDomain[1];
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取文件外链
     * @param bucketName
     * @param region
     * @param fileName
     * @return
     */
    @SneakyThrows
    public String getObjectUrl(String bucketName, String region, String fileName) {
        return minioClientTemplate.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .region(region)
                        .object(fileName)
                        .build());
    }

    /**
     * description: 下载文件
     *
     * @param fileName
     * @return: org.springframework.http.ResponseEntity<byte [ ]>
     */
    public ResponseEntity<byte[]> download(String fileName,String bucketName) {
        ResponseEntity<byte[]> responseEntity = null;
        InputStream in = null;
        ByteArrayOutputStream out = null;
        try {
            in = minioClientTemplate.getObject(GetObjectArgs.builder().bucket(bucketName).object(fileName).build());
            out = new ByteArrayOutputStream();
            IOUtils.copy(in, out);
            //封装返回值
            byte[] bytes = out.toByteArray();
            HttpHeaders headers = new HttpHeaders();
            try {
                headers.add("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            headers.setContentLength(bytes.length);
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setAccessControlExposeHeaders(Arrays.asList("*"));
            responseEntity = new ResponseEntity<byte[]>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return responseEntity;
    }

    /**
     * 文件下载
     * @param fileName 文件名称
     * @param res response
     * @return Boolean
     */
    public void download(String fileName, HttpServletResponse res,String bucketName) {
        GetObjectArgs objectArgs = GetObjectArgs.builder().bucket(bucketName)
                .object(fileName).build();
        try (InputStream response = minioClientTemplate.getObject(objectArgs)){
            byte[] buf = new byte[1024];
            int len;
            try (FastByteArrayOutputStream os = new FastByteArrayOutputStream()){
                while ((len=response.read(buf))!=-1){
                    os.write(buf,0,len);
                }
                os.flush();
                byte[] bytes = os.toByteArray();
                res.setCharacterEncoding("utf-8");
                // 设置强制下载不打开
                // res.setContentType("application/force-download");
                res.addHeader("Content-Disposition", "attachment;fileName=" + fileName);
                try (ServletOutputStream stream = res.getOutputStream()){
                    stream.write(bytes);
                    stream.flush();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public LifecycleConfiguration lifecycleConfiguration(Integer count,String filePath,String bucketName){
        try {
            LifecycleConfiguration config =
                    minioClientTemplate.getBucketLifecycle(
                            GetBucketLifecycleArgs.builder().bucket(bucketName).build());
            List<LifecycleRule> rules = new LinkedList<>();
            if (config != null){
                rules.addAll(config.rules());
            }
            rules.add(
                    new LifecycleRule(
                            Status.ENABLED,
                            null,
                            new Expiration((ZonedDateTime) null, count, null),
                            new RuleFilter(filePath),
                            UUID.randomUUID().toString(),
                            null,
                            null,
                            null));
            return new LifecycleConfiguration(rules);
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 下载多个文件转zip压缩包
     *
     * @param mediaFileEntityList
     * @throws Exception
     */
    public String composeToZip(String bucketName,List<String> mediaFileEntityList,String zipFileName,Boolean delete){

        int i = 0;
        //如果有附件 进行zip处理
        if (mediaFileEntityList != null && mediaFileEntityList.size() > 0) {
            try {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                //被压缩文件流集合
                InputStream[] srcFiles = new InputStream[mediaFileEntityList.size()];
                //被压缩文件名称
                String[] srcFileNames = new String[mediaFileEntityList.size()];
                for (String entity : mediaFileEntityList) {
                    //以下代码为获取图片inputStream
                    InputStream ins = minioClientTemplate.getObject(GetObjectArgs.builder().bucket(bucketName).object(entity).build());
                    if (ins == null) {
                        continue;
                    }
                    //塞入流数组中
                    srcFiles[i] = ins;
                    String[] split = entity.split("/");
                    srcFileNames[i] = split[split.length - 1];
                    i++;
                }
                //多个文件压缩成压缩包返回
                ZipUtil.zip(outputStream, srcFileNames, srcFiles);
                byte[] bytes = outputStream.toByteArray();
                ByteArrayInputStream swapStream = new ByteArrayInputStream(bytes);
                PutObjectArgs objectArgs = PutObjectArgs.builder().bucket(bucketName).object(zipFileName)
                        .stream(swapStream,bytes.length,-1).build();
                minioClientTemplate.putObject(objectArgs);
                if (delete != null && delete){
                    removeObject(mediaFileEntityList,bucketName);
                }
                //获取文件外链
                return getObjectUrl(zipFileName,bucketName);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }


    public void deleteObject(String fileName, String bucketName) {
        try {
            minioClientTemplate.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(fileName).build());
        } catch (Exception e)  {
            log.error("删除对象失败, bucketName[{}], fileName[{}]", bucketName, fileName, e);
        }
    }
}
