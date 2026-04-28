package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author xJh
 * @date 2025/7/29
 **/
@RestController
@RequestMapping("/fixData/updateTerCache")
@RequiredArgsConstructor
@Slf4j
public class UpdateTerCacheController {

    @Autowired
    private CarService carService;

//    private final PositionService positionService;

//    private final LastPositionService lastPositionService;

    @Autowired
    private RedisService redisService;

//    private final LastPositionDao lastPositionDao;

    @Autowired
    private UserService userService;

    public static final String TERMINAL_IMEI_HEAD_LATITUDE = "latitude.";

    // 7月9日的时间戳（UTC8），用于判断是否需要跳过
    // 存在部分数据7.9和7.8不同步，所以往前一天
    private static final long JULY_9_TIMESTAMP = 1751904000000L; // 2025-07-08 00:00:00 UTC8

    // 一天的毫秒数
    private static final long ONE_DAY_MILLIS = 24 * 60 * 60 * 1000L;

    private static final SimpleDateFormat SIMPLE_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


    /**
     * 按客户批量处理 ter.[imei].pos中的pointDt字段。如果是yyyy-MM-dd hh:mm:ss格式的，则将其转换为时间戳。
     *
     * @param userId          用户ID
     * @param includeChildren 是否包含下级用户，默认true
     * @return 处理结果
     */
    @PostMapping("/processDevicesPointDt")
    public String processDevicesPointDt(@RequestParam Long userId,
                                        @RequestParam(defaultValue = "true") Boolean includeChildren) {
        // saas这里是entId
        List<Long> userIds;
        if (includeChildren) {
            userIds = userService.getAllChildId(userId);
        } else {
            userIds = Arrays.asList(userId);
        }

        int totalProcessed = 0;
        int totalFixed = 0;
        int totalSkipped = 0;

        log.info("开始处理用户{}的设备pointDt字段，包含下级用户：{}，共{}个用户", userId, includeChildren, userIds.size());

        for (Long id : userIds) {
            try {
                List<String> imeis = carService.getImeisByEntId(id);
                if (CollUtil.isEmpty(imeis)) {
                    log.debug("用户{}没有设备，跳过", id);
                    continue;
                }

                log.info("处理用户{}的{}台设备", id, imeis.size());

                // 分批处理设备，每批1000台
                List<List<String>> batches = ListUtil.split(imeis, 1000);
                for (List<String> batch : batches) {
                    BatchPointDtResult result = processBatchPointDt(batch);
                    totalProcessed += result.getProcessedCount();
                    totalFixed += result.getFixedCount();
                    totalSkipped += result.getSkippedCount();
                }

            } catch (Exception e) {
                log.error("处理用户{}的设备时发生异常", id, e);
            }
        }

        String finalResult = String.format("pointDt字段处理完成！总处理数：%d，修复数：%d，跳过数：%d",
                totalProcessed, totalFixed, totalSkipped);
        log.info(finalResult);
        return finalResult;
    }

    /*
     * 按客户批量处理stopTime
     */
//    @PostMapping("/processDevicesStopTime")
//    public String processDevicesStopTime(@RequestParam Long userId,
//                                         @RequestParam(defaultValue = "true") Boolean includeChildren) {
//        List<Long> userIds;
//        if (includeChildren) {
//            userIds = userService.getAllChildId(userId);
//        } else {
//            userIds = Arrays.asList(userId);
//        }
//        int totalProcessed = 0;
//        int totalFixed = 0;
//        int totalSkipped = 0;
//
//        log.info("开始处理用户{}的设备stopTime字段，包含下级用户：{}，共{}个用户", userId, includeChildren, userIds.size());
//
//        //获取设备
//        for (Long id : userIds) {
//            try {
//                List<Car> carList = carService.getCarsByUserId(id);
//                if (CollUtil.isEmpty(carList)) {
//                    log.debug("用户{}没有设备，跳过", id);
//                    continue;
//                }
//
//                log.info("处理用户{}的{}台设备", id, carList.size());
//
//                // 分批处理设备，每批1000台
//                List<List<Car>> batches = ListUtil.split(carList, 1000);
//                for (List<Car> batch : batches) {
//                    BatchStopTimeResult result = processBatchStopTime(batch);
//                    totalProcessed += result.getProcessedCount();
//                    totalFixed += result.getFixedCount();
//                    totalSkipped += result.getSkippedCount();
//                }
//
//            } catch (Exception e) {
//                log.error("处理用户{}的设备时发生异常", id, e);
//            }
//        }
//
//        String finalResult = String.format("stopTime字段处理完成！总处理数：%d，修复数：%d，跳过数：%d",
//                totalProcessed, totalFixed, totalSkipped);
//        log.info(finalResult);
//        return finalResult;
//    }

    /**
     * 批量处理stopTime字段
     */
//    private BatchStopTimeResult processBatchStopTime(List<Car> cars) {
//        int processedCount = 0;
//        int fixedCount = 0;
//        int skippedCount = 0;
//
//        // 准备批量Redis操作
//        List<RedisOperation> redisOperations = new ArrayList<>();
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//
//        for (Car car : cars) {
//            try {
//                String imei = car.getImei();
//                if (StringUtil.isBlank(imei)) {
//                    log.debug("设备{}的IMEI为空，跳过", car.getCarId());
//                    skippedCount++;
//                    continue;
//                }
//
//                //1.查看redis中的 ter.[imei]数据
//                String hashId = RedisConstant.TERMINAL_IMEI_HEAD + imei;
//                String stopTimeString = redisService.get(hashId, RedisConstant.REDIS_TER_LAST_STOP);
//
//                if (StringUtil.isBlank(stopTimeString) || "null".equalsIgnoreCase(stopTimeString)) {
//                    log.info("设备{}的stopTime字段为空，跳过", imei);
//                    skippedCount++;
//                    continue;
//                }
//
//                //2.检查里面的字段stop是不是时间戳格式，如果不是时间戳格式，是yyyy-MM-dd或者其他格式要进行标记，但是基本如果不是时间戳就是yyyy-MM-dd hh:mm:ss格式，需要转换时间戳
//                if (isTimestampFormat(stopTimeString)) {
//                    // 已经是时间戳格式，不需要处理
//                    log.info("设备{}的stopTime已经是时间戳格式：{}", imei, stopTimeString);
//                    processedCount++;
//                    continue;
//                }
//
//                // 尝试转换为时间戳
//                Long timestamp = convertToTimestamp(stopTimeString, sdf);
//                if (timestamp != null) {
//                    // 添加到批量更新操作
//                    redisOperations.add(new RedisOperation(hashId, RedisConstant.REDIS_TER_LAST_STOP,
//                            String.valueOf(timestamp)));
//                    log.info("设备{}的stopTime从{}转换为时间戳{}", imei, stopTimeString, timestamp);
//                    fixedCount++;
//                } else {
//                    log.info("设备{}的stopTime格式无法识别：{}", imei, stopTimeString);
//                    skippedCount++;
//                }
//
//                processedCount++;
//
//            } catch (Exception e) {
//                log.error("处理设备{}时发生异常", car.getImei(), e);
//                skippedCount++;
//            }
//        }
//
//        // 批量执行Redis操作
//        if (!redisOperations.isEmpty()) {
//            executeBatchRedisOperations(redisOperations);
//            log.info("批量执行了{}个stopTime修复操作", redisOperations.size());
//        }
//
//        return new BatchStopTimeResult(processedCount, fixedCount, skippedCount);
//    }

    /**
     * 批量处理pointDt字段 - 只更新pos中的pointDt字段，不影响其他字段
     */
    private BatchPointDtResult processBatchPointDt(List<String> imeis) {
        int processedCount = 0;
        int fixedCount = 0;
        int skippedCount = 0;

        // 准备批量Redis操作
        List<RedisOperation> redisOperations = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        for (String imei : imeis) {
            try {
                if (StringUtil.isBlank(imei)) {
                    log.info("设备{}的IMEI为空，跳过");
                    skippedCount++;
                    continue;
                }

                // 获取redis中的pos数据
                String hashId = RedisConstant.TERMINAL_IMEI_HEAD + imei;
                String posRedis = redisService.get(hashId, RedisConstant.REDIS_TER_LAST_POS);

                if (StringUtil.isBlank(posRedis) || "null".equalsIgnoreCase(posRedis)) {
                    log.info("设备{}的pos字段为空，跳过", imei);
                    skippedCount++;
                    continue;
                }

                // 使用JSONObject直接操作，避免对象转换丢失字段
                JSONObject posJsonObject;
                try {
                    posJsonObject = JSONObject.parseObject(posRedis);
                } catch (Exception e) {
                    log.info("设备{}的pos数据JSON解析失败，跳过", imei, e);
                    skippedCount++;
                    continue;
                }

                if (posJsonObject == null || !posJsonObject.containsKey("pointDt")) {
                    log.info("设备{}的pos中没有pointDt字段，跳过", imei);
                    skippedCount++;
                    continue;
                }

                String pointDt = posJsonObject.getString("pointDt");
                if (StringUtil.isBlank(pointDt)) {
                    log.info("设备{}的pointDt字段为空，跳过", imei);
                    skippedCount++;
                    continue;
                }

                // 检查pointDt是否为时间戳格式
                if (isTimestampFormat(pointDt)) {
                    log.info("设备{}的pointDt已经是时间戳格式：{}", imei, pointDt);
                    processedCount++;
                    continue;
                }

                // 尝试转换为时间戳
                Long timestamp = convertToTimestamp(pointDt, sdf);
                if (timestamp != null) {
                    // 只更新pointDt字段，保持其他字段不变
                    posJsonObject.put("pointDt", String.valueOf(timestamp));

                    // 添加到批量更新操作
                    redisOperations.add(new RedisOperation(hashId, RedisConstant.REDIS_TER_LAST_POS,
                            posJsonObject.toJSONString()));
                    log.info("设备{}的pointDt从{}转换为时间戳{}", imei, pointDt, timestamp);
                    fixedCount++;
                } else {
                    log.info("设备{}的pointDt格式无法识别：{}", imei, pointDt);
                    skippedCount++;
                }

                processedCount++;

            } catch (Exception e) {
                log.error("处理设备{}时发生异常", imei, e);
                skippedCount++;
            }
        }

        // 批量执行Redis操作
        if (!redisOperations.isEmpty()) {
            executeBatchRedisOperations(redisOperations);
            log.info("批量执行了{}个pointDt修复操作", redisOperations.size());
        }

        return new BatchPointDtResult(processedCount, fixedCount, skippedCount);
    }

    /**
     * 检查字符串是否为时间戳格式（纯数字且长度合理）
     */
    private boolean isTimestampFormat(String timeString) {
        if (StringUtil.isBlank(timeString)) {
            return false;
        }

        // 检查是否为纯数字
        if (!timeString.matches("^\\d+$")) {
            return false;
        }
        return true;
    }

    /**
     * 将时间字符串转换为时间戳
     */
    private Long convertToTimestamp(String timeString, SimpleDateFormat sdf) {
        if (StringUtil.isBlank(timeString)) {
            return null;
        }

        try {
            // 尝试解析 yyyy-MM-dd HH:mm:ss 格式
            if (timeString.matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$")) {
                Date date = sdf.parse(timeString);
                return date.getTime();
            } else {
                log.warn("时间字符串格式不正确：{}", timeString);
                // 时间格式不对
                return null;
            }

        } catch (ParseException e) {
            log.warn("无法解析时间字符串：{}", timeString, e);
            return null;
        }
    }

    /**
     * stopTime批处理结果封装类
     */
    private static class BatchStopTimeResult {
        private final int processedCount;
        private final int fixedCount;
        private final int skippedCount;

        public BatchStopTimeResult(int processedCount, int fixedCount, int skippedCount) {
            this.processedCount = processedCount;
            this.fixedCount = fixedCount;
            this.skippedCount = skippedCount;
        }

        public int getProcessedCount() {
            return processedCount;
        }

        public int getFixedCount() {
            return fixedCount;
        }

        public int getSkippedCount() {
            return skippedCount;
        }
    }

    /**
     * pointDt批处理结果封装类
     */
    private static class BatchPointDtResult {
        private final int processedCount;
        private final int fixedCount;
        private final int skippedCount;

        public BatchPointDtResult(int processedCount, int fixedCount, int skippedCount) {
            this.processedCount = processedCount;
            this.fixedCount = fixedCount;
            this.skippedCount = skippedCount;
        }

        public int getProcessedCount() {
            return processedCount;
        }

        public int getFixedCount() {
            return fixedCount;
        }

        public int getSkippedCount() {
            return skippedCount;
        }
    }


    /**
     * 修复字段数据 ：pos、stop、latitude.（上一个点位）、pkg（tlastpos表，dataDt时间+8处理）
     * pos:{
     * "alarm": "",
     * "altitude": 100,
     * "dir": 0,
     * "exData": "terminalChargingStatus=0",
     * "exDataMap": {
     * "terminalChargingStatus": "0"
     * },
     * "filterValidAlarm": "",
     * "imei": "863017028865249",
     * "isStop": false,
     * "lat": 46.713562,
     * "lon": 136.733076,
     * "longTime": 1753685947000,
     * "oldDataFlag": false,
     * "pointDt": "1753685947000",
     * "pointType": 1,
     * "redisPointDt": "2025-07-28 06:59:07",
     * "remark": "dt=2025-07-28 06:59:08;",
     * "signalMile": 67,
     * "speed": 6,
     * "statFlag": "0",
     * "status": "",
     * "stopTime": 3,
     * "terStatusFlag": false
     * }
     * latitude.{
     * "calculateType": 1,
     * "imei": "863017028865249",
     * "lat": 46.713562,
     * "lon": 136.733076,
     * "longTime": 1753685947000,
     * "wifiInfoList": []
     * }
     * 1.数据库获取当前数据的最新点位
     * 2.redis获取当前设备的ter.pos信息
     * 3.如果数据库的数据比9号之前早，直接跳过
     * 4.如果数据库的时间比 redis的时间相差一天，不同步，则更新 （对应情况：设备在7.9之前在线，7.9-7.25期间在线上报点位了但是redis数据丢失了，然后25号没有上报，导致redis数据一直停留在7.9的点位）
     *
     * @return
     */
    @PostMapping("/updateTerData")
//    public String update(@RequestBody List<String> imeis) {
//        //        posDb.setStopDt(DateTimeUtil.getUTCTime(position.getLongTime())); 静止时间
//        int processedCount = 0;
//        int skippedCount = 0;
//        int updatedCount = 0;
//        //无需处理activeTime，如果activeTime丢失，通过rabbitmq去发送
//        for (PositionLastDTO positionLast : lastPositionService.getByImeisAndTime(imeis)) {
//            try {
//                //最新的点位数据，从tdesign拿
//                Position position = null;
//                try {
//                    position = positionService.getLastPositionByImei(positionLast.getImei());
//                } catch (Exception e) {
//                    //长时间无数据，认为是静止
//                    position = BeanUtil.copyProperties(positionLast, Position.class);
//                    position.setIsStop(true);
//                    log.warn("设备{}的最新点位数据为空，用最后点位表座兜底", positionLast.getImei());
//                }
//                //保底处理，如果tedesign数据已被删除
//                if (position == null) {
//                    position = BeanUtil.copyProperties(positionLast, Position.class);
//                    //长时间无数据，认为是静止
//                    position.setIsStop(true);
//                }
////                if (position == null) {
////                    log.warn("未找到设备{}的最新点位数据", positionLast.getImei());
////                    skippedCount++;
////                    continue;
////                }
//
//                // 前置判断：检查数据库时间是否在7月9日之前
//                //转为UTC0毫秒 (数据库里的点位时间）
//                String pointDt = positionLast.getPointDt();
//                if (StringUtil.isBlank(pointDt)) {
//                    log.warn("设备{}的pointDt为空,跳过", positionLast.getImei());
//                    skippedCount++;
//                    continue;
//                }
//                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                Date date = sdf.parse(pointDt);
//                //数据库点位时间（utc0）--- 毫秒级时间戳
//                long longTimeDB = date.getTime();
//                //设置Position的longtime 这里是utc8
////                Long longTime = position.getLongTime(); // UTC0毫秒时间 ，这个数据在td里面没有存储
//                // longTime是UTC0时间，需要转换为UTC8进行比较
//                long utc8TimeDB = longTimeDB + 8 * 60 * 60 * 1000L;
//
//                //设置Position的longtime 这里是utc8
//                position.setLongTime(utc8TimeDB);
////              不做判断
////                if (utc8TimeDB < JULY_9_TIMESTAMP) {
////                    //说明当前点位在7月9日之后没有做过数据更新
////                    log.info("数据库存档胡的设备{}的时间早于7月9日，跳过处理", position.getImei());
////                    skippedCount++;
////                    continue;
////                }
//
//                // 获取redis里的pos数据
//                String posRedis = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.REDIS_TER_LAST_POS);
//                PositionRedis posNeedUpdate = null;
//                boolean needUpdate = false;
//
//                if (posRedis != null) {
//                    posNeedUpdate = JSONObject.parseObject(posRedis, PositionRedis.class);
//                    if (posNeedUpdate != null && posNeedUpdate.getLongTime() != null) {
//                        // 检查数据库时间与redis时间的差异
//                        long timeDiff = Math.abs(longTimeDB - posNeedUpdate.getPositionLatitude().getLongTime());
////                        if (timeDiff > ONE_DAY_MILLIS) {
////                            // 时间相差超过一天，需要更新
////                            needUpdate = true;
////                            log.info("设备{}的数据库时间与redis时间相差超过一天，需要更新", position.getImei());
////                        } else {
////                            log.info("设备{}的数据库时间与redis时间相差不超过一天，跳过更新", position.getImei());
////                            skippedCount++;
////                            continue;
////                        }
//                    } else {
//                        // redis数据存在但解析失败或longTime为空，需要更新
//                        needUpdate = true;
//                    }
//                } else {
//                    // redis数据不存在，需要新增
//                    needUpdate = true;
//                }
//
//                if (posNeedUpdate != null) {
//                    // 更新现有数据
//                    posNeedUpdate.setAlarm(position.getAlarm());
//                    posNeedUpdate.setAltitude(position.getAltitude());
//                    posNeedUpdate.setDir(position.getDir());
//                    posNeedUpdate.setExData(position.getExData());
//                    Map<String, String> dataMap = ExDataUtil.getDataMap(position.getExData());
//                    posNeedUpdate.setExDataMap(dataMap);
//                    posNeedUpdate.setIsStop(position.getIsStop());
//                    posNeedUpdate.setLat(position.getLat());
//                    posNeedUpdate.setLon(position.getLon());
//                    posNeedUpdate.setLongTime(position.getLongTime());
//                    posNeedUpdate.setRedisPointDt(position.getPointDt());
//                    posNeedUpdate.setPointType(position.getPointType());
//                    posNeedUpdate.setRemark(position.getRemark());
//                    posNeedUpdate.setMileage(position.getMileage());
//                    posNeedUpdate.setSpeed(position.getSpeed());
//                    posNeedUpdate.setStatFlag(position.getStatFlag());
//                    posNeedUpdate.setStatus(position.getStatus());
//                    posNeedUpdate.setStopTime(position.getStopTime());
//                    posNeedUpdate.setTerStatusFlag(false);
//                    //这里redis存的是时间戳
//                    posNeedUpdate.setPointDt(String.valueOf(longTimeDB));
//                    posNeedUpdate.setPositionLatitude(modifyLatestPosition(position));
//
//                } else {
//                    // redis点位数据不存在的情况，需要新增数据
//                    posNeedUpdate = BeanUtil.copyProperties(position, PositionRedis.class);
//                    posNeedUpdate.setRedisPointDt(position.getPointDt());
//                    posNeedUpdate.setTerStatusFlag(false);
//                    posNeedUpdate.setPositionLatitude(modifyLatestPosition(position));
//                }
//                // 更新在线状态
//                // 3. 更新在线状态
//                Integer online = positionLast.getOnline();
//                if (positionLast.getOnline() == 1 || positionLast.getOnline() == 3) {
//                    online = 1; // 在线状态
//                }
//                redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.REDIS_TER_ONLINE, String.valueOf(online));
//
//                // 插入当前最新点位数据。pos更新完成
//                redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.REDIS_TER_LAST_POS, JSONObject.toJSONString(posNeedUpdate));
//
//                // 更新pkg字段(从tlastpos表拿）
//                String dataDt = positionLast.getDataDt();
//                if (dataDt != null) {
//                    // dataDt格式为yyyy-MM-dd HH:mm:ss，时间为UTC0，需要+8个小时转为UTC8
//                    String utc8DataDt = DateTimeUtil.converUtC0ToLoaclTime(dataDt, 8 * 3600);
//                    //转为long
//                    Date dateDt = sdf.parse(utc8DataDt);
//                    long time = dateDt.getTime();
//                    redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.REDIS_TER_LAST_PKGDT, String.valueOf(time));
//                } else {
//                    log.warn("设备{}的dataDt为空，无法更新pkg字段", position.getImei());
//                }
//
//                updatedCount++;
//                log.info("成功更新设备{}的缓存数据", position.getImei());
//
//                processedCount++;
//            } catch (Exception e) {
//                log.error("处理设备{}时发生异常", positionLast.getImei(), e);
//                skippedCount++;
//            }
//        }
//
//        String result = String.format("处理完成！总处理数：%d，更新数：%d，跳过数：%d", processedCount, updatedCount, skippedCount);
//        log.info(result);
//        return result;
//    }

    //插入latitude.字段和插入pos里的positionLatitude
//    public PositionLatitude modifyLatestPosition(Position position) {
//
//        PositionLatitude positionLatitude = new PositionLatitude();
//        positionLatitude.setImei(position.getImei());
//        positionLatitude.setLat(position.getLat());
//        positionLatitude.setLon(position.getLon());
//        positionLatitude.setLongTime(position.getLongTime());
//        // 默认计算类型
//        positionLatitude.setCalculateType(1);
//        redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + positionLatitude.getImei(), TERMINAL_IMEI_HEAD_LATITUDE, JSONObject.toJSONString(positionLatitude));
//        return positionLatitude;
//    }


    /**
     * 处理离线设备状态
     * 取lastpos
     * 将tlastpos表 和 redis里的状态进行同步
     */
//    @PostMapping("/processOfflineDeviceStatus")
//    public String processOfflineDeviceStatus() {
//        try {
//            String startTime = DateTimeUtil.convertLocalTimeToUTC0("2025-07-08 00:00:00", 8 * 3600);
//            String endTime = DateTimeUtil.convertLocalTimeToUTC0("2025-07-25 23:59:59", 8 * 3600);
//
//            log.info("开始处理离线设备状态同步，时间范围：{} - {}", startTime, endTime);
//
//            // 全量处理范围内的设备离线状态
//            List<PositionLastDTO> positionLastList = lastPositionService.getByImeisAndTimeRange(startTime, endTime);
//
//            if (CollUtil.isEmpty(positionLastList)) {
//                return "没有找到需要处理的设备数据";
//            }
//
//            log.info("找到{}台设备需要处理", positionLastList.size());
//
//            // 分批异步处理，每批2000台设备
//            return processDevicesBatch(positionLastList, 2000);
//
//        } catch (Exception e) {
//            log.error("处理离线设备状态时发生异常", e);
//            return "处理失败：" + e.getMessage();
//        }
//    }

//    public String processOfflineDeviceStatusTest() {
//        try {
//            List<PositionLastDTO> positionLastList = lastPositionService.getByImeisAndTime(Arrays.asList("863017028865249", "863017028939559"));
//
//            if (CollUtil.isEmpty(positionLastList)) {
//                return "没有找到需要处理的设备数据";
//            }
//
//            log.info("找到{}台设备需要处理", positionLastList.size());
//
//            // 分批异步处理，每批2000台设备
//            return processDevicesBatch(positionLastList, 2000);
//
//        } catch (Exception e) {
//            log.error("处理离线设备状态时发生异常", e);
//            return "处理失败：" + e.getMessage();
//        }
//    }

    /**
     * 分批处理设备数据
     */
//    private String processDevicesBatch(List<PositionLastDTO> positionLastList, int batchSize) {
//        List<List<PositionLastDTO>> batches = ListUtil.split(positionLastList, batchSize);
//        int totalBatches = batches.size();
//        int totalProcessed = 0;
//        int totalUpdated = 0;
//        int totalSkipped = 0;
//
//        log.info("分为{}批处理，每批{}台设备", totalBatches, batchSize);
//
//        List<CompletableFuture<BatchResult>> futures = new ArrayList<>();
//
//        for (int i = 0; i < batches.size(); i++) {
//            final int batchIndex = i + 1;
//            final List<PositionLastDTO> batch = batches.get(i);
//
//            CompletableFuture<BatchResult> future = CompletableFuture.supplyAsync(() -> {
//                try {
//                    log.info("开始处理第{}/{}批，设备数量：{}", batchIndex, totalBatches, batch.size());
//                    BatchResult result = updateAllOptimized(batch, batchIndex);
//                    log.info("完成第{}/{}批处理，结果：{}", batchIndex, totalBatches, result);
//                    return result;
//                } catch (Exception e) {
//                    log.error("处理第{}批时发生异常", batchIndex, e);
//                    return new BatchResult(0, 0, batch.size(), "批次" + batchIndex + "处理异常：" + e.getMessage());
//                }
//            });
//
//            futures.add(future);
//        }
//
//        // 等待所有批次完成
//        try {
//            for (CompletableFuture<BatchResult> future : futures) {
//                BatchResult result = future.get();
//                totalProcessed += result.getProcessedCount();
//                totalUpdated += result.getUpdatedCount();
//                totalSkipped += result.getSkippedCount();
//            }
//        } catch (InterruptedException | ExecutionException e) {
//            log.error("等待批处理完成时发生异常", e);
//            return "批处理执行异常：" + e.getMessage();
//        }
//
//        String finalResult = String.format("全部处理完成！总设备数：%d，总更新数：%d，总跳过数：%d",
//                totalProcessed, totalUpdated, totalSkipped);
//        log.info(finalResult);
//        return finalResult;
//    }

    /**
     * 批量更新方法
     */
//    private BatchResult updateAllOptimized(List<PositionLastDTO> positionLastList, int batchIndex) {
//        int processedCount = 0;
//        int skippedCount = 0;
//        int updatedCount = 0;
//
//        // 批量数据准备
//        List<RedisOperation> redisOperations = new ArrayList<>();
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//
//        for (PositionLastDTO positionLast : positionLastList) {
//            try {
//                // 最新的点位数据，从tdengine拿
//                Position position = positionService.getLastPositionByImei(positionLast.getImei());
//                if (position == null) {
//                    log.debug("批次{}：未找到设备{}的最新点位数据", batchIndex, positionLast.getImei());
//                    skippedCount++;
//                    continue;
//                }
//                // lastpos表的点位时间
//                String pointDt = positionLast.getPointDt();
//                if (StringUtil.isBlank(pointDt)) {
//                    log.debug("批次{}：设备{}的pointDt为空,跳过", batchIndex, positionLast.getImei());
//                    skippedCount++;
//                    continue;
//                }
//
//                Date date = sdf.parse(pointDt);
//                long longTimeDB = date.getTime();
//                long utc8TimeDB = longTimeDB + 8 * 60 * 60 * 1000L;
//                position.setLongTime(utc8TimeDB);
//
//
//                // 检查是否需要更新 (都需要更新）
////                if (!needsUpdate(position, longTimeDB)) {
////                    log.debug("批次{}：设备{}不需要更新", batchIndex, position.getImei());
////                    skippedCount++;
////                    continue;
////                }
//
//                // 准备Redis操作数据
//                PositionRedis posNeedUpdate = preparePositionRedis(position, positionLast);
//                if (posNeedUpdate != null) {
//                    // 添加到批量操作列表
//                    addRedisOperations(redisOperations, position, positionLast, posNeedUpdate, sdf);
//                }
//                updatedCount++;
//                processedCount++;
//
//            } catch (Exception e) {
//                log.error("批次{}：处理设备{}时发生异常", batchIndex, positionLast.getImei(), e);
//                skippedCount++;
//            }
//        }
//
//        // 批量执行Redis操作
//        if (!redisOperations.isEmpty()) {
//            executeBatchRedisOperations(redisOperations);
//            log.info("批次{}：批量执行了{}个Redis操作", batchIndex, redisOperations.size());
//        }
//
//        return new BatchResult(processedCount, updatedCount, skippedCount,
//                String.format("批次%d处理完成", batchIndex));
//    }

    /**
     * 检查是否需要更新
     */
//    private boolean needsUpdate(Position position, long longTimeDB) {
//        try {
//            String posRedis = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(),
//                    RedisConstant.REDIS_TER_LAST_POS);
//            if (posRedis == null) {
//                return true; // Redis数据不存在，需要新增
//            }
//
//            PositionRedis posNeedUpdate = JSONObject.parseObject(posRedis, PositionRedis.class);
//            if (posNeedUpdate == null || posNeedUpdate.getPositionLatitude() == null ||
//                    posNeedUpdate.getPositionLatitude().getLongTime() == null) {
//                return true; // Redis数据异常，需要更新
//            }
//
//            // 检查数据库时间与redis时间的差异 (去掉时间判断）
////            long timeDiff = Math.abs(longTimeDB - posNeedUpdate.getPositionLatitude().getLongTime());
////            return timeDiff > ONE_DAY_MILLIS; // 时间相差超过一天才更新
//            return true; // 暂时去掉时间判断，每次都更新
//        } catch (Exception e) {
//            log.warn("检查设备{}是否需要更新时发生异常，默认需要更新", position.getImei(), e);
//            return true;
//        }
//    }

    /**
     * 准备PositionRedis对象
     */
//    private PositionRedis preparePositionRedis(Position position, PositionLastDTO positionLast) throws ParseException {
//        // 先尝试获取现有数据
//        String posRedis = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(),
//                RedisConstant.REDIS_TER_LAST_POS);
//        PositionRedis posNeedUpdate = null;
//
//        if (posRedis != null) {
//            try {
//                posNeedUpdate = JSONObject.parseObject(posRedis, PositionRedis.class);
//            } catch (Exception e) {
//                log.warn("解析设备{}的Redis数据失败，创建新数据", position.getImei(), e);
//            }
//        }
//        if (posNeedUpdate != null) {
//            //如果定位时间一致，则过滤
//            if (posNeedUpdate.getRedisPointDt().equals(positionLast.getPointDt())) {
//                log.info("设备{}的Redis点位时间与数据库一致，跳过更新", position.getImei());
//                return null; // 如果Redis中的点位时间与数据库一致，
//            }
//
//            // 更新现有数据
//            updatePositionRedis(posNeedUpdate, position, positionLast);
//        } else {
//            // 创建新数据
//            posNeedUpdate = BeanUtil.copyProperties(position, PositionRedis.class);
//            posNeedUpdate.setRedisPointDt(position.getPointDt());
//            posNeedUpdate.setTerStatusFlag(false);
//        }
//
//        // 设置位置信息
//        posNeedUpdate.setPositionLatitude(createPositionLatitude(position));
//        return posNeedUpdate;
//    }

    /**
     * 更新PositionRedis对象
     */
//    private void updatePositionRedis(PositionRedis posNeedUpdate, Position position, PositionLastDTO positionLast) throws ParseException {
//        posNeedUpdate.setAlarm(position.getAlarm());
//        posNeedUpdate.setAltitude(position.getAltitude());
//        posNeedUpdate.setDir(position.getDir());
//        posNeedUpdate.setExData(position.getExData());
//        posNeedUpdate.setExDataMap(ExDataUtil.getDataMap(position.getExData()));
//        posNeedUpdate.setIsStop(position.getIsStop());
//        posNeedUpdate.setLat(position.getLat());
//        posNeedUpdate.setLon(position.getLon());
//        posNeedUpdate.setLongTime(position.getLongTime());
//        posNeedUpdate.setRedisPointDt(position.getPointDt());
//        posNeedUpdate.setPointType(position.getPointType());
//        posNeedUpdate.setRemark(position.getRemark());
//        posNeedUpdate.setMileage(position.getMileage());
//        posNeedUpdate.setSpeed(position.getSpeed());
//        posNeedUpdate.setStatFlag(position.getStatFlag());
//        posNeedUpdate.setStatus(position.getStatus());
//        Date date = SIMPLE_DATE_FORMAT.parse(positionLast.getPointDt());
//        long longTimeDB = date.getTime();
//        //这里redis存的是时间戳
//        posNeedUpdate.setPointDt(String.valueOf(longTimeDB));
//        posNeedUpdate.setStopTime(position.getStopTime());
//        posNeedUpdate.setTerStatusFlag(false);
//    }

    /**
     * 创建PositionLatitude对象
     */
//    private PositionLatitude createPositionLatitude(Position position) {
//        PositionLatitude positionLatitude = new PositionLatitude();
//        positionLatitude.setImei(position.getImei());
//        positionLatitude.setLat(position.getLat());
//        positionLatitude.setLon(position.getLon());
//        positionLatitude.setLongTime(position.getLongTime());
//        positionLatitude.setCalculateType(1);
//        return positionLatitude;
//    }

    /**
     * 添加Redis操作到批量操作列表
     */
//    private void addRedisOperations(List<RedisOperation> operations, Position position,
//                                    PositionLastDTO positionLast, PositionRedis posNeedUpdate,
//                                    SimpleDateFormat sdf) throws Exception {
//        String imeiKey = RedisConstant.TERMINAL_IMEI_HEAD + position.getImei();
//
//        // 1. 更新pos数据
//        operations.add(new RedisOperation(imeiKey, RedisConstant.REDIS_TER_LAST_POS,
//                JSONObject.toJSONString(posNeedUpdate)));
//
//        // 2. 更新latitude数据
//        operations.add(new RedisOperation(imeiKey, TERMINAL_IMEI_HEAD_LATITUDE,
//                JSONObject.toJSONString(posNeedUpdate.getPositionLatitude())));
//
//        // 3. 更新在线状态
//        Integer online = positionLast.getOnline();
//        if (positionLast.getOnline() == 1 || positionLast.getOnline() == 3) {
//            online = 1; // 在线状态
//        }
//        operations.add(new RedisOperation(imeiKey, RedisConstant.REDIS_TER_ONLINE,
//                String.valueOf(online)));
//
//        // 4. 更新pkg字段
//        String dataDt = positionLast.getDataDt();
//        if (dataDt != null) {
//            String utc8DataDt = DateTimeUtil.converUtC0ToLoaclTime(dataDt, 8 * 3600);
//            Date dateDt = sdf.parse(utc8DataDt);
//            long time = dateDt.getTime();
//            operations.add(new RedisOperation(imeiKey, RedisConstant.REDIS_TER_LAST_PKGDT,
//                    String.valueOf(time)));
//        }
//    }

    /**
     * 批量执行Redis操作
     */
    private void executeBatchRedisOperations(List<RedisOperation> operations) {
        try {
            // 按hashId分组操作
            Map<String, Map<String, String>> groupedOperations = new HashMap<>();

            for (RedisOperation operation : operations) {
                groupedOperations.computeIfAbsent(operation.getHashId(), k -> new HashMap<>())
                        .put(operation.getField(), operation.getValue());
            }

            // 使用现有的hset批量操作方法
            for (Map.Entry<String, Map<String, String>> entry : groupedOperations.entrySet()) {
                redisService.setAll(entry.getKey(), entry.getValue());
            }

        } catch (Exception e) {
            log.error("批量执行Redis操作时发生异常", e);
            // 如果批量操作失败，回退到单个操作
            for (RedisOperation operation : operations) {
                try {
                    redisService.set(operation.getHashId(), operation.getField(), operation.getValue());
                } catch (Exception ex) {
                    log.error("执行单个Redis操作失败：{}", operation, ex);
                }
            }
        }
    }

    /**
     * Redis操作封装类
     */
    private static class RedisOperation {
        private final String hashId;
        private final String field;
        private final String value;

        public RedisOperation(String hashId, String field, String value) {
            this.hashId = hashId;
            this.field = field;
            this.value = value;
        }

        public String getHashId() {
            return hashId;
        }

        public String getField() {
            return field;
        }

        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return String.format("Redis清洗数据批量操作：{hashId='%s', field='%s', value='%s'}",
                    hashId, field, value);
        }
    }

    /**
     * 批处理结果封装类
     */
    private static class BatchResult {
        private final int processedCount;
        private final int updatedCount;
        private final int skippedCount;
        private final String message;

        public BatchResult(int processedCount, int updatedCount, int skippedCount, String message) {
            this.processedCount = processedCount;
            this.updatedCount = updatedCount;
            this.skippedCount = skippedCount;
            this.message = message;
        }

        public int getProcessedCount() {
            return processedCount;
        }

        public int getUpdatedCount() {
            return updatedCount;
        }

        public int getSkippedCount() {
            return skippedCount;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return String.format("批量更新结果：{processed=%d, updated=%d, skipped=%d, message='%s'}",
                    processedCount, updatedCount, skippedCount, message);
        }
    }


}
