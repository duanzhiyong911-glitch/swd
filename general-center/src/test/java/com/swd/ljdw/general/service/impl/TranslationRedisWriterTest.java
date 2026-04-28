package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.commons.constant.AlarmTypeEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.general.constant.translate.FenceSpeedingAlarmDetailTableHeaders;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import com.swd.ljdw.general.mapper.core.LanguageTransMapper;
import com.swd.ljdw.general.minio.MinioProperties;
import com.swd.ljdw.general.minio.MinioUtils;
import com.swd.ljdw.general.service.LanguageTransService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.io.RandomAccessFile;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author LSY
 * @since 2023/9/8
 */
@Slf4j
@SpringBootTest
class TranslationRedisWriterTest {

    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private MinioUtils minioUtils;
    @Autowired
    private MinioProperties minioProperties;
    @Test
    @Disabled
    void init() {
        int batch = 1000;
        for (int i = 0; i < 10; i++) {
            int start = i * batch;
            int end = start + batch;
            Map<String, String> map = IntStream.range(start, end)
                    .boxed()
                    .collect(Collectors.toMap(Objects::toString, Objects::toString));
            redisTemplate.<String, String>opsForHash()
                    .putAll(RedisConstant.getTranslationLangKey(TranslationTypeEnum.ERROR.getType(), "test"), map);
        }
    }

    @Test
    void get() {
        int batch = 100;
        for (int i = 0; i < 100; i++) {
            int start = i * batch;
            int end = start + batch;
            List<String> collect = IntStream.range(start, end)
                    .boxed()
                    .map(Objects::toString)
                    .collect(Collectors.toList());
            List<String> strings = redisTemplate.<String, String>opsForHash().multiGet(RedisConstant.getTranslationLangKey(TranslationTypeEnum.ERROR.getType(),"test"), collect);
            log.info(JacksonUtils.getBeanToJson(strings));
        }
    }

    @Test
    void sss(){
        minioUtils.makeBucket("ljdw");
    }

    @Test
    void createFolder(){
        minioUtils.uploadObject("ljdw","sss.PNG","D:\\lintest\\111.PNG",null);
    }

    @Test
    void getUrl(){
        System.out.println(minioUtils.getObjectUrl("sss.PNG", "ljdw"));
    }

    @Test
    public void uploadfiles(){
        try{

            RandomAccessFile movfile = new RandomAccessFile("D:\\lintest\\2d08e659-801c-4305-bb03-df5299cf7b86.amr", "rw");
            long size = movfile.length();
            int batch = (int)size/9;
            int last = (int)size-batch*8;
            long l = System.currentTimeMillis();
            log.info("开始:"+l);
            for (int i = 1;i<=8 ;i++){
                byte[] a = new byte[batch];
                movfile.seek(batch*(i-1));
                movfile.read(a,0,batch);
                minioUtils.putObject(a,"ljdw","files/amrFile/"+i+".amr");
            }
            byte[]a10= new byte[last];
            movfile.seek(batch*8);
            movfile.read(a10,0,last);
            minioUtils.putObject(a10,"ljdw","files/amrFile/"+9+".amr");
            long l1 = System.currentTimeMillis();
            log.info("结束："+l1);
            log.info("时间差111：{}",l1 - l);
        }catch (Exception e){

        }
    }

    @Autowired
    private LanguageTransMapper languageTransMapper;

    @Test
    public void compose(){
        List<LanguageTrans> all = languageTransMapper.getAll();
        System.err.println(all);

        long l = System.currentTimeMillis();
        log.info("开始:"+l);
        minioUtils.composeFiles("ljdw","files/amrFile","1112.amr",true);
        long l1 = System.currentTimeMillis();
        log.info("结束："+l1);
        log.info("时间差222：{}",l1 - l);
    }


    @Autowired
    private LanguageTransService languageTransService;
    @Test
    public void traslate(){

        String lang = "cn";
        Map<Integer, String> translate1 = languageTransService.translate(FenceSpeedingAlarmDetailTableHeaders.TRANS_TYPE, FenceSpeedingAlarmDetailTableHeaders.TRANS_CODE_LIST, lang);
        System.out.println("超速头部"+translate1);

        List<Integer>         fenceTypeEnLists = Collections.singletonList(AlarmTypeEnum.ALARM_114.getTranCode());
        Map<Integer, String>  translate2        = languageTransService.translate(AlarmTypeEnum.TRANS_TYPE, fenceTypeEnLists, lang);
        System.out.println("超速报警方式"+translate2);


        List<Integer> fenceTypeEnLists2 = Arrays.asList(AlarmTypeEnum.ALARM_26.getTranCode(), AlarmTypeEnum.ALARM_27.getTranCode(),AlarmTypeEnum.ALARM_114.getTranCode());
        Map<Integer, String> translate3 = languageTransService.translate(AlarmTypeEnum.TRANS_TYPE, fenceTypeEnLists2, lang);
        System.out.println("围栏报警方式"+translate3);
    }
}