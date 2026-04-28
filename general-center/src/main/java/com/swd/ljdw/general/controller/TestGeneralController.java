package com.swd.ljdw.general.controller;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.swd.ljdw.api.feign.general.RemoteTestGeneralService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.convertor.TestGeneralConvertor;
import com.swd.ljdw.general.entity.dto.TestGeneralPageCurrentTableResDto;
import com.swd.ljdw.general.entity.dto.TestGeneralPageMultiTableResDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveReqDto;
import com.swd.ljdw.general.entity.dto.TestGeneralSaveResDto;
import com.swd.ljdw.general.entity.dto.feign.TestUserPageMultiTableResDto;
import com.swd.ljdw.general.entity.dto.mq.AppPushMsgDto;
import com.swd.ljdw.general.entity.dto.mq.push.TestPushDTO;
import com.swd.ljdw.general.entity.po.Image;
import com.swd.ljdw.general.entity.po.TestGeneral;
import com.swd.ljdw.general.feign.UserServiceFeign;
import com.swd.ljdw.general.mapper.core.ImageDao;
import com.swd.ljdw.general.service.PushService;
import com.swd.ljdw.general.service.SentinelOpenapiUserCallService;
import com.swd.ljdw.general.service.TestGeneralService;
import com.swd.ljdw.general.util.HttpClientUtils;
import com.swd.ljdw.general.util.RedissonUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.util.websocket.WebSocketUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/testgeneral")
@Api(tags = "测试通用")
public class TestGeneralController extends AbstractController implements RemoteTestGeneralService {
    @Autowired
    private TestGeneralService testGeneralService;
    
    @Autowired
    RedissonUtils redissonUtils;
    
    @Autowired
    HttpClientUtils httpClientUtils;
    
    @Resource
    UserServiceFeign userServiceFeign;
    @Autowired
    private PushService pushService;
    @Autowired
    private ImageDao imageDao;
    
    /**
     * 数据保存例子
     *
     * @return
     */
    @ApiOperation("数据保存例子")
    @ApiOperationSupport(author = "ivan", order = 1)
    @PostMapping(consumes = {"application/json"}, produces = {"application/json"})
    public JsonResult<TestGeneralSaveResDto> save(@RequestBody TestGeneralSaveReqDto testGeneralSaveReqDto) {
        TestGeneralSaveResDto resDto = testGeneralService.save(testGeneralSaveReqDto);
        return JsonResponseUtil.succ(resDto);
    }
    
    /**
     * 单表分页查询例子
     *
     * @return
     */
    @ApiOperation("单表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 2)
    @GetMapping(produces = {"application/json"})
    public JsonResult<List<TestGeneralPageCurrentTableResDto>> pageCurrentTable(@RequestParam Map<String, Object> params) {
        IPage<TestGeneral> pageResult = testGeneralService.pageCurrentTable(params);
        List<TestGeneralPageCurrentTableResDto> dtos = pageResult.getRecords().stream().map(e -> TestGeneralConvertor.INSTANCE.pageCurrentTableFromPo(e)).collect(Collectors.toList());
        return JsonResponseUtil.succ(dtos, (int) pageResult.getTotal(), (int) pageResult.getPages(), (int) pageResult.getSize());
    }
    
    /**
     * 多表分页查询例子
     */
    @ApiOperation("多表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 3)
    @GetMapping(value = "/list", produces = {"application/json"})
    public JsonResult<List<TestGeneralPageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params) {
        IPage<TestGeneralPageMultiTableResDto> dtoIPage = testGeneralService.findUserByPage(params);
        //        try {
        //            Thread.sleep(50 * 1000);
        //        } catch (InterruptedException e) {
        //            e.printStackTrace();
        //        }
        return JsonResponseUtil.succ(dtoIPage.getRecords(), (int) dtoIPage.getTotal(), (int) dtoIPage.getPages(), (int) dtoIPage.getSize());
    }
    
    @ApiOperation("单个测试通用信息查询例子")
    @ApiOperationSupport(author = "ivan", order = 4)
    @GetMapping(value = "/{id}", produces = {"application/json"})
    public JsonResult<TestGeneral> pageMultiTable(@PathVariable("id") Long id) {
        TestGeneral testGeneral = testGeneralService.selectById(id);
        return JsonResponseUtil.succ(testGeneral);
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
                    Thread.sleep(10 * 1000); // 工作10s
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
    
    /**
     * 通过 Feign 来调用测试用户分页查询接口
     *
     * @return
     */
    @GetMapping(value = "/user/list", produces = {"application/json"})
    public JsonResult<List<TestUserPageMultiTableResDto>> pageMultiTableUser(@RequestParam Map<String, Object> params) {
        return userServiceFeign.pageMultiTable(params);
    }
    
    @PostMapping("/sendMessage")
    @ApiOperation("测试厂商推送信息")
    public String sendMessageTest(@RequestBody TestPushDTO pushDTO) {
        Assert.notBlank(pushDTO.getConfigName(), "configName不能为空");
        // 主要更换推送类型和设备ID
        String clientType = pushDTO.getConfigName().substring("client".length()); // client1 - 1, client7 - 7
        AppPushMsgDto appPushMsgDto = new AppPushMsgDto();
        appPushMsgDto.setClientType(Integer.parseInt(clientType));
        appPushMsgDto.setRegistrationId(pushDTO.getClientId());
        appPushMsgDto.setAlertContent(pushDTO.getTitle());
        appPushMsgDto.setMsgTitle(pushDTO.getTitle());
        appPushMsgDto.setMsgContent(pushDTO.getBody());
        appPushMsgDto.setExtrasParams(JSONObject.toJSONString(pushDTO.getExtraParam()));
        appPushMsgDto.setExtrasParamMap(pushDTO.getExtraParam());
        appPushMsgDto.setPushType(pushDTO.getPushTypeId());
        pushService.handlePush(appPushMsgDto);
        return "成功";
    }
    
    
    @Override
    public void testSeata() {
        imageDao.insert(Image.builder()
                .imageId("9999999999999")
                .imageType("image/png")
                .createTime("2099-01-01 00:00:00")
                .url("http://www.baidu.com")
                .ossType(0)
                .build());
    }
    
    @GetMapping("/testPath")
    public void testPath(HttpServletRequest request) {
        log.info("testPath = {}", request.getRequestURI());
    }
    
    @GetMapping("/SyncCarAndEnterprise")
    public JsonResult<String> SyncCarAndEnterprise() {
        log.info("开始全量同步car和enterprise");
        TokenUser user = getTokenUser();
        if (!user.getEntId().equals(1L)) {
            JsonResponseUtil.fail();
        }
        return JsonResponseUtil.succ(testGeneralService.SyncCarAndEnterprise());
    }

    @PostMapping("/sendMessage/{entId}")
    public JsonResult<Void> sendMessage(@PathVariable("entId") Long entId,@RequestParam("message") String message) {
        log.info("webscoket 发送消息, entId:{}, message:{}", entId, message);
        WebSocketUtils.sendMessage(entId, message);
        return JsonResponseUtil.succ();
    }


    @Autowired
    private SentinelOpenapiUserCallService sentinelOpenapiUserCallService;

    @GetMapping("/userCallNumToDB")
    public JsonResult<String> userCallNumToDB() {
        sentinelOpenapiUserCallService.userCallNumToDB();
        return JsonResponseUtil.succ("redis同步到db成功......");
    }

    // @GetMapping("/testJsonResponse")
    // public JsonResult<List<Long>> testJsonResponse(Boolean isError) {
    //     JsonResult<List<Long>> result = payService.testJsonResponse(isError);
    //     return JsonResponseUtil.succ(result.getData(), result.getTotal());
    // }

}
