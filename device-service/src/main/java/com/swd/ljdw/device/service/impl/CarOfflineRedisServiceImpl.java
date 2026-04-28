package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.CarSta;
import com.swd.ljdw.device.entity.pojo.vo.OfflineCarVo;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.service.CarOfflineRedisService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.VersionService;
import com.swd.ljdw.device.util.LogUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author xJh
 * @date 2025/8/9
 **/
@Service
@AllArgsConstructor
public class CarOfflineRedisServiceImpl implements CarOfflineRedisService {

    private final CarDao carDao;

    private final RedisService redisService;

    private final UserService userService;

    private final EnterpriseService enterpriseService;

    private final VersionService versionService;

    /**
     * 统一线程池用于并发处理
     * 核心线程数：CPU核心数 * 2，IO密集
     */
    private final ExecutorService executorService = Executors.newFixedThreadPool(
            Math.max(8, Runtime.getRuntime().availableProcessors() * 2),
            r -> {
                Thread thread = new Thread(r, "offline-car-query-" + System.nanoTime());
                thread.setDaemon(true);
                return thread;
            }
    );

    @Override
    public Integer queryOfflineCarPageCountFromRedis(OfflineCarVo offlineCarVo) {
        List<CarSta> allOfflineCars = getAllOfflineCars(offlineCarVo);
        return allOfflineCars.size();
    }


    //
    @Override
    public OfflineCarResult queryOfflineCarWithTotalFromRedis(OfflineCarVo offlineCarVo,Boolean export) {


        List<CarSta> allOfflineCars = getAllOfflineCars(offlineCarVo);

        // 获取总数
        Integer totalCount = allOfflineCars.size();

        if (allOfflineCars.isEmpty()) {
            return new OfflineCarResult(Collections.emptyList(), totalCount);
        }

        // 内存分页
        List<CarSta> pagedResults = getPagedResults(allOfflineCars, offlineCarVo,export);
        //统一对时间进行处理,东八转UTC0
        for (CarSta carSta : pagedResults) {
            if (StringUtil.isNotBlank(carSta.getDataDt())) {
                carSta.setDataDt(DateTimeUtil.convertLocalTimeToUTC0(carSta.getDataDt(),8*60*60));
            }
        }
        // 为分页结果补齐用户名信息
        addUserNames(pagedResults);

        return new OfflineCarResult(pagedResults, totalCount);
    }

    /**
     * 获取所有离线车辆（实时查询）
     */
    private List<CarSta> getAllOfflineCars(OfflineCarVo offlineCarVo) {
        List<Long> versionIdList = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_OFFLINE_STATISTICS);
        String parentLink = null;
        if (offlineCarVo.getRecursion()) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(offlineCarVo.getEntId());
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
        }

        // 2. 获取所有候选车辆 （这里只能拿全部设备）
        Map<String, Object> params = new HashMap<>();
        params.put("entId", offlineCarVo.getEntId());
        params.put("currentTime", DateTimeUtil.getUTCNowTime());
        params.put("parentLink", parentLink);
        params.put("subFlag", offlineCarVo.getRecursion()?1:0);
        params.put("versionIdList", versionIdList);
        List<CarSta> carStaList = carDao.queryOfflineCarAll(params);
        if (carStaList.isEmpty()) {
            return Collections.emptyList();
        }


        // 3. 通过Redis获取状态数据并过滤离线车辆
        return getOfflineCarsFromRedis(
                carStaList,
                parseTimeParam(offlineCarVo.getStartTime()),
                parseTimeParam(offlineCarVo.getEndTime())
        );
    }

    /**
     * 内存分页
     */
    private List<CarSta> getPagedResults(List<CarSta> allResults, OfflineCarVo offlineCarVo, Boolean export) {
        // 导出，返回1w
        if (export) {
            return allResults.stream()
                    .limit(BatchLimitConstant.MAX_COUNT_10000)
                    .collect(Collectors.toList());
        }

        int pageIndex = offlineCarVo.getPageIndex();
        int pageSize = offlineCarVo.getPageSize();

        // 偏移量
        int startIndex = (pageIndex - 1) * pageSize;

        // 处理超出范围的情况
        if (startIndex >= allResults.size() || startIndex < 0) {
            return Collections.emptyList();
        }

        int endIndex = Math.min(allResults.size(), startIndex + pageSize);

        return allResults.subList(startIndex, endIndex);
    }

    /**
     * 解析时间参数
     */
    private Integer parseTimeParam(String timeParam) {
        if (StringUtil.isBlank(timeParam)) {
            return null;
        }
        try {
            return Integer.parseInt(timeParam);
        } catch (NumberFormatException e) {
            LogUtil.warn("时间参数格式错误: " + timeParam);
            return null;
        }
    }





    /**
     * 构建需要获取的Redis字段列表
     */
    private List<String> buildFieldList() {
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT); // 最后心跳时间
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);     // 在线状态
        fieldList.add(RedisConstant.REDIS_TER_TYPE);       // 设备类型（用于判断有线/无线）
        return fieldList;
    }

    /**
     * 批量获取Redis数据
     */
    private Map<String, Map<String, String>> getRedisDataByPipeline(List<String> hashIds, List<String> fieldList) {
        if (hashIds == null || hashIds.isEmpty()) {
            return Collections.emptyMap();
        }

        final int totalSize = hashIds.size();
        // 固定批次大小
        final int batchSize = BatchLimitConstant.MAX_COUNT_3000;

        LogUtil.info("Redis批量查询开始，总数量: " + totalSize + ", 批次大小: " + batchSize);

        if (totalSize <= batchSize) {
            // 小数据量直接查询
            return getSingleBatchRedisData(hashIds, fieldList);
        } else {
            // 大数据量多线程处理
            return getMultiBatchRedisData(hashIds, fieldList, batchSize);
        }
    }

    /**
     * 单批次Redis数据获取
     */
    private Map<String, Map<String, String>> getSingleBatchRedisData(List<String> hashIds, List<String> fieldList) {
        try {
            Map<String, Map<String, String>> result = redisService.getByHashIdsSlave(hashIds, fieldList);
            return result != null ? result : Collections.emptyMap();
        } catch (Exception e) {
            LogUtil.error("Redis单批次获取数据失败，size: " + hashIds.size(), e);
            return Collections.emptyMap();
        }
    }

    /**
     * 多批次并发Redis数据获取
     */
    private Map<String, Map<String, String>> getMultiBatchRedisData(List<String> hashIds, List<String> fieldList, int batchSize) {
        final int totalSize = hashIds.size();
        final Map<String, Map<String, String>> result = new HashMap<>();
        final List<CompletableFuture<Map<String, Map<String, String>>>> futures = new ArrayList<>();

        // 创建批次任务
        for (int i = 0; i < totalSize; i += batchSize) {
            final int startIndex = i;
            final int endIndex = Math.min(i + batchSize, totalSize);
            final List<String> batch = hashIds.subList(startIndex, endIndex);

            CompletableFuture<Map<String, Map<String, String>>> future = CompletableFuture.supplyAsync(() -> {
                try {
                    Map<String, Map<String, String>> batchResult = redisService.getByHashIdsSlave(batch, fieldList);
                    LogUtil.debug("Redis批次查询完成，batch: " + startIndex + "-" + endIndex +
                            ", 结果数量: " + (batchResult != null ? batchResult.size() : 0));
                    return batchResult != null ? batchResult : Collections.emptyMap();
                } catch (Exception e) {
                    LogUtil.error("Redis批次查询失败，batch: " + startIndex + "-" + endIndex, e);
                    return Collections.emptyMap();
                }
            }, executorService);

            futures.add(future);
        }

        // 等待所有批次完成并合并结果
        try {
            for (CompletableFuture<Map<String, Map<String, String>>> future : futures) {
                Map<String, Map<String, String>> batchResult = future.get(30, TimeUnit.SECONDS);
                if (batchResult != null && !batchResult.isEmpty()) {
                    result.putAll(batchResult);
                }
            }
            LogUtil.info("Redis并发查询完成，总批次数: " + futures.size() + ", 总结果数量: " + result.size());
        } catch (Exception e) {
            LogUtil.error("Redis并发查询超时或失败", e);
        }

        return result;
    }

    /**
     * 从Redis获取车辆状态并过滤离线车辆
     */
    private List<CarSta> getOfflineCarsFromRedis(List<CarSta> cars, Integer startTime, Integer endTime) {
        if (cars == null || cars.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 构建hashId列表
        List<String> hashIds = cars.stream()
                .map(CarSta::getImei)
                .filter(StringUtil::isNotBlank)
                .map(RedisUtil::getTerHashId)
                .collect(Collectors.toList());

        if (hashIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 批量获取Redis数据
        List<String> fieldList = buildFieldList();
        //异步开pipeline
        Map<String, Map<String, String>> redisResult = getRedisDataByPipeline(hashIds, fieldList);

        if (redisResult.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 统一多线程处理离线判断
        return processOfflineCarsWithThreadPool(cars, redisResult, startTime, endTime);
    }

    /**
     * 多线程分批处理离线车辆
     */
    private List<CarSta> processOfflineCarsWithThreadPool(List<CarSta> cars,
                                                          Map<String, Map<String, String>> redisResult,
                                                          Integer startTime, Integer endTime) {
        final int totalSize = cars.size();
        final int batchSize = 1000; // 固定批次大小，简化逻辑

        LogUtil.info("开始多线程处理离线车辆，总数量: " + totalSize + ", 批次大小: " + batchSize);

        if (totalSize <= batchSize) {
            // 小数据量直接处理
            return processSingleBatchOfflineCars(cars, redisResult, startTime, endTime);
        } else {
            // 大数据量多线程处理
            return processMultiBatchOfflineCars(cars, redisResult, startTime, endTime, batchSize);
        }
    }

    /**
     * 单批次处理离线车辆
     */
    private List<CarSta> processSingleBatchOfflineCars(List<CarSta> cars,
                                                       Map<String, Map<String, String>> redisResult,
                                                       Integer startTime, Integer endTime) {
        List<CarSta> offlineCars = new ArrayList<>();

        for (CarSta car : cars) {
            String imei = car.getImei();
            if (StringUtil.isBlank(imei)) continue;

            String hashId = RedisUtil.getTerHashId(imei);
            Map<String, String> dataMap = redisResult.get(hashId);
            if (dataMap == null) {
                LogUtil.warn("Redis无车辆信息数据，carId=" + car.getCarId() + ", imei=" + imei);
                continue;
            }
            //这个时间的东八区的
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            //以东八区的时间计算，最终再转换为客户的时间
            if (isOfflineInTimeRange(heartTimeString, onlineString, imei, startTime, endTime)) {
                offlineCars.add(buildCarSta(car, heartTimeString));
            }
        }

        return offlineCars;
    }

    /**
     * 多批次并发处理离线车辆
     */
    private List<CarSta> processMultiBatchOfflineCars(List<CarSta> cars,
                                                      Map<String, Map<String, String>> redisResult,
                                                      Integer startTime, Integer endTime, int batchSize) {
        final int totalSize = cars.size();
        final List<CarSta> offlineCars = new ArrayList<>();
        final List<CompletableFuture<List<CarSta>>> futures = new ArrayList<>();

        // 创建批次任务
        for (int i = 0; i < totalSize; i += batchSize) {
            final int startIndex = i;
            final int endIndex = Math.min(i + batchSize, totalSize);
            final List<CarSta> batch = cars.subList(startIndex, endIndex);

            CompletableFuture<List<CarSta>> future = CompletableFuture.supplyAsync(() -> {
                return processSingleBatchOfflineCars(batch, redisResult, startTime, endTime);
            }, executorService);

            futures.add(future);
        }

        // 等待所有批次完成并合并结果
        try {
            for (CompletableFuture<List<CarSta>> future : futures) {
                List<CarSta> batchResult = future.get(60, TimeUnit.SECONDS);
                if (batchResult != null && !batchResult.isEmpty()) {
                    offlineCars.addAll(batchResult);
                }
            }
            LogUtil.info("多线程离线车辆处理完成，总批次数: " + futures.size() + ", 离线车辆数量: " + offlineCars.size());
        } catch (Exception e) {
            LogUtil.error("多线程离线车辆处理超时或失败", e);
        }

        return offlineCars;
    }

    /**
     * 判断车辆是否在指定时间范围内离线
     */
    private boolean isOfflineInTimeRange(String heartTimeString, String onlineString, String imei, Integer startTime, Integer endTime) {
        // 1. 快速检查在线状态
        if (StringUtil.isBlank(onlineString)) {
            return false;
        }

        // 在线状态必须为0才视为离线
        int onlineStatus;
        try {
            onlineStatus = Integer.parseInt(onlineString);
        } catch (NumberFormatException e) {
            LogUtil.warn("在线状态格式错误，imei=" + imei + ", onlineString=" + onlineString);
            return false;
        }

        if (onlineStatus != 0) {
            return false;
        }

        // 2. 检查心跳时间
        if (StringUtil.isBlank(heartTimeString)) {
            return false;
        }

        long heartTime;
        try {
            heartTime = Long.parseLong(heartTimeString);
        } catch (NumberFormatException e) {
            LogUtil.warn("心跳时间格式错误，imei=" + imei + ", heartTimeString=" + heartTimeString);
            return false;
        }

        // 3. 计算离线时长（秒）
        long currentTimeMillis = System.currentTimeMillis();
        long offlineDurationSeconds = (currentTimeMillis - heartTime) / 1000;
//        if ("351840620132515".equals(imei)){
//            LogUtil.info("心跳时间: " + heartTimeString);
//            LogUtil.info("当前时间: " + currentTimeMillis);
//            LogUtil.info("离线时长（秒）: " + offlineDurationSeconds);
//        }
        // 4. 检查时间范围
        if (startTime != null && startTime > 0 && offlineDurationSeconds < startTime) {
            return false;
        }
        if (endTime != null && endTime > 0 && offlineDurationSeconds > endTime) {
            return false;
        }

        return true;
    }

    /**
     * 构建CarSta对象
     */
    private CarSta buildCarSta(CarSta car, String heartTimeString) {
//        CarSta carSta = new CarSta();
//        carSta.setCarId(car.getCarId());
//        carSta.setImei(car.getImei());
//        carSta.setUserId(car.getUserId());
//        carSta.setMachineName(car.getMachineName());
//        carSta.setSimNO(car.getSimNO());
//        carSta.setMachineType(car.getMachineType());
//        carSta.setPlatformTime(car.getPlatformTime());
//        carSta.setServiceTime(car.getServiceTime() != null ? car.getServiceTime() : car.getPlatformTime());
//        carSta.setServiceState(car.getServiceState());


        // 设置最后心跳时间作为离线开始时间
        if (StringUtil.isNotBlank(heartTimeString)) {
            try {
                long heartTime = Long.parseLong(heartTimeString);
                String s = DateTimeUtil.timestampToStDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), heartTime);
                car.setDataDt(s);
            } catch (NumberFormatException e) {
                LogUtil.warn("心跳时间格式错误，carId=" + car.getCarId() + ", heartTimeString=" + heartTimeString);
            }
        }

        return car;
    }

    /**
     * 添加用户名称信息
     */
    private void addUserNames(List<CarSta> carStaList) {
        if (CollectionUtils.isNotEmpty(carStaList)){
            Set<Long> entIdList = carStaList.stream()
                    .map(CarSta::getEntId)
                    .collect(Collectors.toSet());
            Map<Long/* entId */, String/* entName */> entNameMap = userService.getEntNameMap(entIdList);
            carStaList.forEach(carSta->carSta.setEntName(entNameMap.get(carSta.getEntId())));
        }
    }

    @Override
    public void shutdown() {
        try {
            executorService.shutdown();

            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }

            LogUtil.info("离线车辆查询服务线程池已关闭");
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
