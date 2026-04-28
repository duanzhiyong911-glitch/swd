package com.swd.ljdw.multimedia.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.convertor.TestMediaConvertor;
import com.swd.ljdw.multimedia.entity.dto.TestMediaPageCurrentTableResDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaPageMultiTableResDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveReqDto;
import com.swd.ljdw.multimedia.entity.dto.TestMediaSaveResDto;
import com.swd.ljdw.multimedia.entity.po.TestMedia;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.service.TestMediaService;
import com.swd.ljdw.multimedia.service.VideoStorageService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.FtpUtil;
import com.swd.ljdw.multimedia.util.HttpClientUtils;
import com.swd.ljdw.multimedia.util.RedissonUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/testmedia")
@Api(tags = "测试媒体")
public class TestMediaController {
    @Autowired
    private TestMediaService testMediaService;

    @Autowired
    RedissonUtils redissonUtils;

    @Autowired
    HttpClientUtils httpClientUtils;
    
    @Autowired
    private FtpUtil ftpUtil;
    
    @Autowired
    private VideoStorageService videoStorageService;
    @Autowired
    private CarService carService;

    /**
     * 数据保存例子
     * @return
     */
    @ApiOperation("数据保存例子")
    @ApiOperationSupport(author = "ivan", order = 1)
    @PostMapping(consumes = {"application/json"}, produces = {"application/json"})
    @GlobalTransactional
    public JsonResult save(@RequestBody TestMediaSaveReqDto testMediaSaveReqDto) {
        TestMediaSaveResDto resDto = testMediaService.save(testMediaSaveReqDto);
        return JsonResponseUtil.succ(resDto);
    }

    /**
     * 单表分页查询例子
     * @return
     */
    @ApiOperation("单表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 2)
    @GetMapping(produces = {"application/json"})
    public JsonResult<List<TestMediaPageCurrentTableResDto>> pageCurrentTable(@RequestParam Map<String, Object> params) {
        IPage<TestMedia> pageResult = testMediaService.pageCurrentTable(params);
        List<TestMediaPageCurrentTableResDto> dtos = pageResult.getRecords().stream().map( e -> TestMediaConvertor.INSTANCE.pageCurrentTableFromPo(e)).collect(Collectors.toList());
        return JsonResponseUtil.succ(dtos, (int)pageResult.getTotal(), (int)pageResult.getPages(), (int)pageResult.getSize());
    }

    /**
     * 多表分页查询例子
     */
    @ApiOperation("多表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 3)
    @GetMapping(value = "/list", produces = {"application/json"})
    public JsonResult<List<TestMediaPageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params){
        IPage<TestMediaPageMultiTableResDto> dtoIPage = testMediaService.findMediaByPage(params);
//        try {
//            Thread.sleep(50 * 1000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
        return JsonResponseUtil.succ(dtoIPage.getRecords(), (int)dtoIPage.getTotal(), (int)dtoIPage.getPages(), (int)dtoIPage.getSize());
    }

    @ApiOperation("单个测试用户信息查询例子")
    @ApiOperationSupport(author = "ivan", order = 4)
    @GetMapping(value = "/{id}", produces = {"application/json"})
    public JsonResult<TestMedia> pageMultiTable(@PathVariable("id") Long id){
        TestMedia testMedia = testMediaService.selectById(id);
        return JsonResponseUtil.succ(testMedia);
    }

    //

    /**
     * 测试抢锁，不开启看门狗，工作时间选 10s, 40s演示不同的效果
     */
    @GetMapping("/testLock")
    public void testLock() {
        for (int i = 0; i < 5; i++) {
            new Thread(() -> {
                redissonUtils.tryLockWithoutDog("LOCK");
                try {
                    Thread.sleep(40 * 1000); //工作10s
                } catch (InterruptedException e) {
                    log.error(e.getMessage());
                }
                redissonUtils.unlock("LOCK");
            }).start();
        }
    }

    /**
     * 测试看门狗
     */
    @PostMapping("/testLock")
    public void post() {
        try {
            if (redissonUtils.tryLockWithDog("LOCK")) {
                // 业务逻辑
                log.info("开始业务逻辑");
                Thread.sleep(100 * 1000);
            } else {
                // 处理获取锁失败的逻辑
                log.info("获取锁失败");
            }
        } catch (Exception e) {
            log.error("处理异常：", e);
        } finally {
            redissonUtils.unlock("LOCK");
        }
    }

    /**
     * HttpClient测试
     */
    @GetMapping("/httpclient")
    public String test() throws Exception {
        String str = httpClientUtils.doGet("http://www.baidu.com");
        log.info(str);
        return str;
    }
    
    
    @ApiOperation("测试ftp上传")
    @GetMapping("/testFtp")
    public JsonResult testFtp() {
        ftpUtil.testControl();
        return JsonResponseUtil.succ();
    }
    
    @ApiOperation("测试ftp格式转换")
    @PostMapping("/testFtpFormat/{id}")
    public JsonResult testFtpFormat(@PathVariable String id) {
        VideoStorage vs = videoStorageService.getById(id);
        if (vs == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto car = carService.getCarDtoByCarId(vs.getDeviceId());
        String s = FtpUtil.fsToMp4(vs, car.getImei());
        return JsonResponseUtil.succ(s);
    }
    
    @ApiOperation("测试ftp合并视频")
    @PostMapping("/testFtpMergeVideo/{id}")
    public JsonResult testFtpMergeVideo(@PathVariable String id) {
        VideoStorage vs = videoStorageService.getById(id);
        if (vs == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto car = carService.getCarDtoByCarId(vs.getDeviceId());
        String s = FtpUtil.mergeVideo(vs, car.getImei());
        return JsonResponseUtil.succ(s);
    }
    
    @ApiOperation("测试ftp删除视频")
    @PostMapping("/testFtpDeleteVideo/{id}")
    public JsonResult testFtpDeleteVideo(@PathVariable String id) {
        
        VideoStorage vs = videoStorageService.getById(id);
        if (vs == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto car = carService.getCarDtoByCarId(vs.getDeviceId());
        boolean s = FtpUtil.deleteVideo(car.getImei(), vs.getDownloadUrl());
        return JsonResponseUtil.succ(s);
    }
    
    @ApiOperation("测试取消")
    @GetMapping("/testCancel")
    public JsonResult testCancel() {
        ftpUtil.testCancel();
        return JsonResponseUtil.succ();
    }
    
    @ApiOperation("测试获取文件大小")
    @GetMapping("/testGetFileSize/{id}")
    public JsonResult testGetFileSize(@PathVariable String id) {
        VideoStorage vs = videoStorageService.getById(id);
        Long deviceId = vs.getDeviceId();
        CarDto car = carService.getCarDtoByCarId(deviceId);
        Long videoFileSize = FtpUtil.getVideoFileSize(car.getImei(), vs.getDownloadUrl());
        vs.setFileSize(videoFileSize);
        videoStorageService.updateById(vs);
        return JsonResponseUtil.succ(videoFileSize);
    }

    @ApiOperation("测试qps")
    @GetMapping("/testqps")
    public JsonResult<String> testqps() {
        try {
            // 十秒
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return JsonResponseUtil.succ("测试qps");
    }

    @ApiOperation("测试qps2")
    @GetMapping("/testqps2")
    public JsonResult<String> testqps2() {
        try {
            // 十秒
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return JsonResponseUtil.succ("测试qps2");
    }

}
