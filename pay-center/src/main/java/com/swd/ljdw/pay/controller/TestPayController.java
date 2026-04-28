package com.swd.ljdw.pay.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.pay.convertor.TestPayConvertor;
import com.swd.ljdw.pay.entity.dto.TestPayPageCurrentTableResDto;
import com.swd.ljdw.pay.entity.dto.TestPayPageMultiTableResDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveReqDto;
import com.swd.ljdw.pay.entity.dto.TestPaySaveResDto;
import com.swd.ljdw.pay.entity.dto.feign.TestUserPageMultiTableResDto;
import com.swd.ljdw.pay.entity.po.TestPay;
import com.swd.ljdw.pay.service.TestPayService;
import com.swd.ljdw.pay.util.HttpClientUtils;
import com.swd.ljdw.pay.util.RedissonUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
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
@RequestMapping("/testpay")
@Api(tags = "测试支付")
public class TestPayController {
    @Autowired
    private TestPayService testPayService;

    @Autowired
    RedissonUtils redissonUtils;

    @Autowired
    HttpClientUtils httpClientUtils;

//    @Resource
//    UserServiceFeign userServiceFeign;

    /**
     * 数据保存例子
     * @return
     */
    @ApiOperation("数据保存例子")
    @ApiOperationSupport(author = "ivan", order = 1)
    @PostMapping(consumes = {"application/json"}, produces = {"application/json"})
    public JsonResult<TestPaySaveResDto> save(@RequestBody TestPaySaveReqDto testPaySaveReqDto) {
        TestPaySaveResDto resDto = testPayService.save(testPaySaveReqDto);
        return JsonResponseUtil.succ(resDto);
    }

    /**
     * 单表分页查询例子
     * @return
     */
    @ApiOperation("单表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 2)
    @GetMapping(produces = {"application/json"})
    public JsonResult<List<TestPayPageCurrentTableResDto>> pageCurrentTable(@RequestParam Map<String, Object> params) {
        IPage<TestPay> pageResult = testPayService.pageCurrentTable(params);
        List<TestPayPageCurrentTableResDto> dtos = pageResult.getRecords().stream().map( e -> TestPayConvertor.INSTANCE.pageCurrentTableFromPo(e)).collect(Collectors.toList());
        return JsonResponseUtil.succ(dtos, (int)pageResult.getTotal(), (int)pageResult.getPages(), (int)pageResult.getSize());
    }

    /**
     * 多表分页查询例子
     */
    @ApiOperation("多表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 3)
    @GetMapping(value = "/list", produces = {"application/json"})
    public JsonResult<List<TestPayPageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params){
        IPage<TestPayPageMultiTableResDto> dtoIPage = testPayService.findUserByPage(params);
//        try {
//            Thread.sleep(50 * 1000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
        return JsonResponseUtil.succ(dtoIPage.getRecords(), (int)dtoIPage.getTotal(), (int)dtoIPage.getPages(), (int)dtoIPage.getSize());
    }

    @ApiOperation("单个测试支付信息查询例子")
    @ApiOperationSupport(author = "ivan", order = 4)
    @GetMapping(value = "/{id}", produces = {"application/json"})
    public JsonResult<TestPay> pageMultiTable(@PathVariable("id") Long id){
        TestPay testPay = testPayService.selectById(id);
        return JsonResponseUtil.succ(testPay);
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
                    Thread.sleep(10 * 1000); //工作10s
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
//
//    /**
//     * 通过 Feign 来调用测试用户分页查询接口
//     * @return
//     */
//    @GetMapping(value = "/user/list", produces = {"application/json"})
//    public JsonResult<List<TestUserPageMultiTableResDto>> pageMultiTableUser(@RequestParam Map<String, Object> params){
//        return userServiceFeign.pageMultiTable(params);
//    }



}
