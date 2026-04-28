package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteTestDeviceService;
import com.swd.ljdw.api.pojo.device.TestDevicePageMultiTableResDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveReqDto;
import com.swd.ljdw.api.pojo.device.TestDeviceSaveResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.device.convertor.TestDeviceConvertor;
import com.swd.ljdw.device.entity.dto.TestDevicePageCurrentTableResDto;
import com.swd.ljdw.device.entity.dto.feign.TestUserPageMultiTableResDto;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.SaasCarVersion;
import com.swd.ljdw.device.entity.po.TestDevice;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.service.CarJoinDataCleanService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import com.swd.ljdw.device.service.TestDeviceService;
import com.swd.ljdw.device.util.*;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static com.swd.ljdw.commons.constant.VersionConstant.*;
import static com.swd.ljdw.commons.util.RedisUtil.DEVICE_VERSION_KEY;
import static com.swd.ljdw.device.util.CarStatusUtil.comparelifeLongFreeTime;

@Slf4j
@RestController
@RequestMapping("/testdevice")
@Api(tags = "测试设备")
public class TestDeviceController implements RemoteTestDeviceService {

    @Resource
    private HttpServletRequest request;

    @Autowired
    private TestDeviceService testDeviceService;

    @Autowired
    RedissonUtils redissonUtils;

    @Autowired
    HttpClientUtils httpClientUtils;

    @Autowired
    private CarDao carMapper;

    @Autowired
    private RedisUtils redisUtil;
    @Autowired
    private ThreadPoolTaskExecutor orderShipThreadPool;

    @Value("${spring.profiles.active}")
    private String prefix;

    @Autowired
    private SaasCarVersionService saasCarVersionService;

    @Autowired
    private CarJoinDataCleanService carJoinDataCleanService;

    /**
     * 数据保存例子
     * @return
     */
    @Override
    @ApiOperation("数据保存例子")
    @ApiOperationSupport(author = "ivan", order = 1)
    @PostMapping(consumes = {"application/json"}, produces = {"application/json"})
    public JsonResult<TestDeviceSaveResDto> save(@RequestBody TestDeviceSaveReqDto testDeviceSaveReqDto) {
        log.info("userInfo : " + request.getHeader("userInfo"));
        TestDeviceSaveResDto resDto = testDeviceService.save(testDeviceSaveReqDto);
        return JsonResponseUtil.succ(resDto);
    }


    /**
     * 单表分页查询例子
     * @return
     */
    @ApiOperation("单表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 2)
    @GetMapping(produces = {"application/json"})
    public JsonResult<List<TestDevicePageCurrentTableResDto>> pageCurrentTable(@RequestParam Map<String, Object> params) {
        log.info("userInfo : " + request.getHeader("userInfo"));
        IPage<TestDevice> pageResult = testDeviceService.pageCurrentTable(params);
        List<TestDevicePageCurrentTableResDto> dtos = pageResult.getRecords().stream().map( e -> TestDeviceConvertor.INSTANCE.pageCurrentTableFromPo(e)).collect(Collectors.toList());
        return JsonResponseUtil.succ(dtos, (int)pageResult.getTotal(), (int)pageResult.getPages(), (int)pageResult.getSize());
    }

    /**
     * 多表分页查询例子
     */
    @Override
    @ApiOperation("多表分页查询例子")
    @ApiOperationSupport(author = "ivan", order = 3)
    @GetMapping(value = "/list", produces = {"application/json"})
    public JsonResult<List<TestDevicePageMultiTableResDto>> pageMultiTable(@RequestParam Map<String, Object> params){
        IPage<TestDevicePageMultiTableResDto> dtoIPage = testDeviceService.findUserByPage(params);
        try {
            Thread.sleep(50 * 1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return JsonResponseUtil.succ(dtoIPage.getRecords(), (int)dtoIPage.getTotal(), (int)dtoIPage.getPages(), (int)dtoIPage.getSize());
    }

    @ApiOperation("单个测试设备信息查询例子")
    @ApiOperationSupport(author = "ivan", order = 4)
    @GetMapping(value = "/{id}", produces = {"application/json"})
    public JsonResult<TestDevice> pageMultiTable(@PathVariable("id") Long id){
        TestDevice testDevice = testDeviceService.selectById(id);
        return JsonResponseUtil.succ(testDevice);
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

    /**
     * 通过 Feign 来调用测试用户分页查询接口
     * @return
     */
    @GetMapping(value = "/user/list", produces = {"application/json"})
    public JsonResult<List<TestUserPageMultiTableResDto>> pageMultiTableUser(@RequestParam Map<String, Object> params){
//        return userServiceFeign.pageMultiTable(params);
        return null;
    }

    /**
     * 通过 Feign 来调用测试用户分页查询接口
     * @return
     */
    @PostMapping(value = "/testExport")
    public JsonResult<Void> testExport(HttpServletResponse response){
        List<String[]> data = Lists.newArrayList();
        String[] da = new String[]{"1","2025-02-14 04:26:53","113.434153","23.168661","0.00","北","开","凝彩路, 科学城, 联和街道, 黄埔区, 广州市, 广东省, 510663, 中国"};
        data.add(da);
        String tableHeads = "跟踪详细信息统计|0,7;车牌号: V6-127024|0,1#总里程: 0.00M|2,2#总次数: 49:0:0|5,2;统计时间: 2025-02-13 12:53:01~2025-02-15 13:53:01|0,2#行驶时长: 0:0:0|3,3#制表时间: 2025-02-26 13:54:56|7,0;序号|0,0#定位时间|1,0#经度|2,0#纬度|3,0#速度km/h|4,0#定位时间|5,0#ACC统计|6,0#地址|7,0#";
        List<List<String>> rows = new ArrayList<>();
        for (String[] item : data) {
            rows.add(Arrays.asList(item));
        }
        System.err.println(JSON.toJSONString(rows));
        ExportExcelUtils.exportPosHisToExcel(response, tableHeads, DateTimeUtil.getNowTimeyyyyMMdd(), data);
        return null;
    }


    /**
     * t_saas_car_version 数据迁移
     * @return
     */
    @PostMapping(value = "/dataTransfer/{entId}")
    public JsonResult<String> dataTransfer(@PathVariable Long entId){
        Long swd = 1L;
        if (!swd.equals(entId)){
            return JsonResponseUtil.fail("权限不足");
        }
        orderShipThreadPool.execute(()->{
            log.info("saasCarVersion 开始数据迁移。。。。");
            long startTime = System.currentTimeMillis();
            Integer pageIndex = 1;
            Integer pageSize = 5000;
            while (true) {
                Integer rowCount = pageSize;
                Integer rowIndex = pageSize * (pageIndex - 1);
                List<Car> carList = this.getCarList(rowIndex, rowCount);
                if (CollectionUtils.isEmpty(carList)) {
                    break;
                } else {
                    List<SaasCarVersion> saasCarVersionList = new ArrayList<>();
                    log.info("当前查询批次：{}, 查询条数：{}", pageIndex, carList.size());
                    orderShipThreadPool.execute(()->{
                        for (Car car : carList) {
                            try {
                                // 套餐版本，1.标准版本 2.免费版本
                                Integer packVersion = car.getPackVersion();
                                SaasCarVersion saasCarVersion = new SaasCarVersion();
                                saasCarVersion.setCarId(car.getCarId());
                                saasCarVersion.setImei(car.getImei());
                                Long versionId = 0L;
                                if (Objects.isNull(packVersion) || packVersion.equals(1)) {
                                    versionId = STANDAR_VERSION_ID;
                                } else if (packVersion.equals(2)) {
                                    versionId = BASE_VERSION_ID;
                                } else if (packVersion.equals(4)) {
                                    versionId = VIDEO_VERSION_ID;
                                } else if (packVersion.equals(3)) {
                                    versionId = PROFESSION_VERSION_ID;
                                }
                                if (versionId <= 0L) {
                                    log.error("packVersion error,packVersion:[{}], carId:[{}]", packVersion, car.getCarId());
                                    continue;
                                }
                                String nowTime = DateTimeUtil.getNowTime();
                                Date utcNowTimeDate = DateTimeUtil.getUTCNowTimeDate();
                                Boolean lifetime = DateTimeUtil.compare_date(comparelifeLongFreeTime, car.getServiceTime());
                                Integer status = null;
                                if (Objects.isNull(car.getActiveTime())){
                                    status = 1;
                                } else {
                                    status = DateTimeUtil.compare_date(car.getCustomExpireTime(), nowTime) ? 3 : 2;
                                }
                                saasCarVersion.setVersionId(versionId);
                                saasCarVersion.setLifetime(lifetime);
                                // 版本服务状态：1.未启用 2.启用中 3.已到期
                                saasCarVersion.setStatus(status);
                                //
                                saasCarVersion.setDeleted(0);
                                saasCarVersion.setCreateTime(utcNowTimeDate);
                                saasCarVersion.setUpdateTime(utcNowTimeDate);
                                saasCarVersionList.add(saasCarVersion);
                                if (status.equals(2) || status.equals(1)) {
                                    long liveTime = DateTimeUtil.diffSeconds(car.getCustomExpireTime(), nowTime);
                                    String key = DEVICE_VERSION_KEY + saasCarVersion.getCarId();
                                    redisUtil.set(key, saasCarVersion.getVersionId(), liveTime);
                                }
                            } catch (Exception e){
                                log.error("处理设备版本关系出错，car：{}", JSON.toJSONString(car), e);
                            }
                        }
                        this.saveBatchSaasCarVersions(saasCarVersionList);
                    });
                    pageIndex++;
                }
            }
            long endTime = System.currentTimeMillis();
            log.info("saasCarVersion 开始数据迁移完成，消耗时间：{}", endTime-startTime);
        });
        return JsonResponseUtil.succ("t_saas_car_version 数据迁移开始");
    }

    /**
     * 清洗 car_join 用户到期时间：遍历car表并推送同步消息
     */
    @ApiOperation("清洗car_join用户到期时间")
    @PostMapping(value = "/cleanCarJoinCustomExpireTime")
    public JsonResult<String> cleanCarJoinCustomExpireTime(@RequestParam(value = "pageSize", required = false, defaultValue = "500") Integer pageSize) {
        orderShipThreadPool.execute(() -> carJoinDataCleanService.cleanCarJoinCustomExpireTime(pageSize));
        return JsonResponseUtil.succ("清洗任务已提交，按批次推送car_join更新");
    }

    public List<Car> getCarList(Integer rowIndex, Integer rowCount) {
        return carMapper.queryPage(rowIndex, rowCount);
    }

    public void saveBatchSaasCarVersions(List<SaasCarVersion> saasCarVersionList){
        saasCarVersionService.saveBatch(saasCarVersionList);
    }


}
