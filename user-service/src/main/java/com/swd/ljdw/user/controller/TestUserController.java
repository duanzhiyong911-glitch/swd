package com.swd.ljdw.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.swd.ljdw.api.feign.device.RemoteTestDeviceService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.TestUserConvertor;
import com.swd.ljdw.user.entity.dto.TestUserPageCurrentTableResDto;
import com.swd.ljdw.user.entity.dto.TestUserPageMultiTableResDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveReqDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveReqDto;
import com.swd.ljdw.user.entity.dto.TestUserSaveResDto;
import com.swd.ljdw.user.entity.dto.feign.*;
import com.swd.ljdw.user.entity.po.TestUser;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.TestUserService;
import com.swd.ljdw.user.util.RedissonUtils;
import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/testuser")
@Api(tags = "测试用户")
public class TestUserController extends AbstractController {
    @Autowired
    private TestUserService testUserService;

    @Autowired
    RedissonUtils redissonUtils;

//    @Autowired
//    HttpClientUtils httpClientUtils;

    @Resource
    HttpServletRequest request;

    @Resource
    RemoteTestDeviceService remoteTestDeviceService;

//    @Resource
//    DeviceServiceFeign deviceServiceFeign;
//
//    @Resource
//    LocationServiceFeign locationServiceFeign;
//
//    @Resource
//    MultimediaServiceFeign multimediaServiceFeign;
//
//    @Resource
//    PayServiceFeign payServiceFeign;
//
//    @Resource
//    GeneralServiceFeign generalServiceFeign;'
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private ThreadPoolTaskExecutor commonUserThreadPool;

    /**
     * 数据保存例子
     * @return
     */
    @ApiOperation("数据保存例子")
    @ApiOperationSupport(author = "ivan", order = 1)
    @PostMapping(consumes = {"application/json"}, produces = {"application/json"})
    @GlobalTransactional
    public JsonResult save(@RequestBody TestUserSaveReqDto testUserSaveReqDto) {
        log.info("userInfo : " + request.getHeader("userInfo"));
        TestUserSaveResDto resDto = testUserService.save(testUserSaveReqDto);

        TestDeviceSaveReqDto deviceSaveReqDto = new TestDeviceSaveReqDto();
        deviceSaveReqDto.setName(testUserSaveReqDto.getDeviceName());
        deviceSaveReqDto.setDesc(testUserSaveReqDto.getDeviceDesc());
        deviceSaveReqDto.setUserId(resDto.getUserTestId());
        remoteTestDeviceService.save(deviceSaveReqDto);

//        TestLocationSaveReqDto locationSaveReqDto = new TestLocationSaveReqDto();
//        locationSaveReqDto.setName(testUserSaveReqDto.getLocationName());
//        locationSaveReqDto.setDesc(testUserSaveReqDto.getLocationDesc());
//        locationSaveReqDto.setUserId(resDto.getUserTestId());
//        locationServiceFeign.save(locationSaveReqDto);

//        TestMediaSaveReqDto mediaSaveReqDto = new TestMediaSaveReqDto();
//        mediaSaveReqDto.setName(testUserSaveReqDto.getMediaName());
//        mediaSaveReqDto.setDesc(testUserSaveReqDto.getMediaDesc());
//        mediaSaveReqDto.setUserId(resDto.getUserTestId());
//        multimediaServiceFeign.save(mediaSaveReqDto);

//        TestPaySaveReqDto paySaveReqDto = new TestPaySaveReqDto();
//        paySaveReqDto.setName(testUserSaveReqDto.getPayName());
//        paySaveReqDto.setDesc(testUserSaveReqDto.getPayDesc());
//        paySaveReqDto.setUserId(resDto.getUserTestId());
//        payServiceFeign.save(paySaveReqDto);

//        TestGeneralSaveReqDto generalSaveReqDto = new TestGeneralSaveReqDto();
//        generalSaveReqDto.setName(testUserSaveReqDto.getGeneralName());
//        generalSaveReqDto.setDesc(testUserSaveReqDto.getGeneralDesc());
//        generalSaveReqDto.setUserId(resDto.getUserTestId());
//        generalServiceFeign.save(generalSaveReqDto);

        return JsonResponseUtil.succ(resDto);
    }

    /**
     * 单表分页查询例子
     * @return
     */
    @ApiOperation("单表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 2)
    @GetMapping(produces = {"application/json"})
    public JsonResult<List<TestUserPageCurrentTableResDto>> pageCurrentTable(@RequestParam Map<String, Object> params) {
        log.info("userInfo : " + request.getHeader("userInfo"));
        User user = getUser();
        log.info("tokenUser:" + user);
        IPage<TestUser> pageResult = testUserService.pageCurrentTable(params);
        List<TestUserPageCurrentTableResDto> dtos = pageResult.getRecords().stream().map( e -> TestUserConvertor.INSTANCE.pageCurrentTableFromPo(e)).collect(Collectors.toList());
//        try {
//            Thread.sleep(5 * 1000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
        return JsonResponseUtil.succ(dtos, (int)pageResult.getTotal(), (int)pageResult.getPages(), (int)pageResult.getSize());
    }

    /**
     * 多表分页查询例子
     */
    @ApiOperation("多表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 3)
    @GetMapping(value = "/list", produces = {"application/json"})
    public JsonResult<List<TestUserPageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params){
        IPage<TestUserPageMultiTableResDto> dtoIPage = testUserService.findUserByPage(params);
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
    public JsonResult<TestUser> pageMultiTable(@PathVariable("id") Long id){
        TestUser testUser = testUserService.selectById(id);
        return JsonResponseUtil.succ(testUser);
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
            if (redissonUtils.tryLockWithDog("LUA_LOCK")) {
                // 业务逻辑
                log.info("开始业务逻辑");
                Thread.sleep(5 * 1000);
            } else {
                // 处理获取锁失败的逻辑
                log.info("获取锁失败");
            }
        } catch (Exception e) {
            log.error("处理异常：", e);
        } finally {
            redissonUtils.unlock("LUA_LOCK");
        }
    }
//
//    /**
//     * HttpClient测试
//     */
//    @GetMapping("/httpclient")
//    public String test() throws Exception {
//        String str = httpClientUtils.doGet("http://www.baidu.com");
//        log.info(str);
//        return str;
//    }

    /**
     * 通过 Feign 来调用测试用户分页查询接口
     * @return
     */
    @GetMapping(value = "/device/list", produces = {"application/json"})
    public JsonResult<List<TestDevicePageMultiTableResDto>> pageMultiTableUser(@RequestParam Map<String, Object> params){
//        return deviceServiceFeign.pageMultiTable(params);
        return null;
    }

    /**
     * 通过 Feign 来调用测试用户分页查询接口
     * @return
     */
    @GetMapping(value = "countAllChildrenDeviceByParentLink", produces = {"application/json"})
    public JsonResult<Void> countAllChildrenDeviceByParentLink(){
        long startTime = System.currentTimeMillis();
        commonUserThreadPool.submit(()->{
            log.info("统计全量设备开始");
            enterpriseService.countAllChildrenDeviceByEntId(1L, null, true);
            log.info("统计全量设备结束，耗时：{}", System.currentTimeMillis() - startTime);
        });
        return JsonResponseUtil.succ();
    }

    @GetMapping(value = "countAllChildrenDeviceByParentLink/{entId}", produces = {"application/json"})
    public JsonResult<Void> countAllChildrenDeviceByParentLinkByEntId(@PathVariable("entId") Long entId){
        long startTime = System.currentTimeMillis();
        commonUserThreadPool.submit(()->{
            log.info("统计全量设备开始");
            enterpriseService.countAllChildrenDeviceByEntId(entId, null, true);
            log.info("统计全量设备结束，耗时：{}", System.currentTimeMillis() - startTime);
        });
        return JsonResponseUtil.succ();
    }



}
