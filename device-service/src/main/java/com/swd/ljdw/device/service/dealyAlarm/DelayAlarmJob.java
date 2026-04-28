package com.swd.ljdw.device.service.dealyAlarm;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmTypeConfig;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.mapper.core.DelayAlarmCarConfigMapper;
import com.swd.ljdw.device.mapper.core.DelayAlarmTypeConfigMapper;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.dealyAlarm.handler.AlarmHandler;
import com.swd.ljdw.device.service.dealyAlarm.utils.DelayAlarmRedisPipelineHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * 通用延迟告警处理定时任务，每分钟执行一次
 * 处理Redis延迟队列中的告警
 * <p>
 *    延迟队列的作用是针对设备处于离线时/停车状态 时进行告警开启的情况，需要根据配置的分钟数延迟判断这个区间是否满足告警（
 *   如离线时配置时开启30分钟的离线告警，需要30分钟后查看这30分钟内是否都处于离线）。
 *
 * </p>
 *
 * @author xJh
 * @date 2025/7/3
 **/
@Slf4j
@Component
@RequiredArgsConstructor
@CustomJob(cron = "0 */1 * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class DelayAlarmJob extends BaseSimpleJob {

    private final RedisService redisService;

    private final DelayAlarmService delayAlarmService;

    private final Executor delayQueueAlarmExecutor;

    private final DelayAlarmTypeConfigMapper configMapper;

    private final DelayAlarmCarConfigMapper carConfigMapper;

    private final CarStatusService carStatusService;

    private final List<AlarmHandler> alarmHandlers;

    private final DelayAlarmRedisPipelineHelper pipelineHelper;

    private final DelayAlarmTypeConfigMapper delayAlarmTypeConfigMapper;


    // 批处理大小
    private static final int BATCH_SIZE = 500;
    // 单次获取的最大告警数量
    private static final int MAX_FETCH_SIZE = 1000;
    
    // Redis延迟队列key前缀
    private static final String QUEUE_KEY_PREFIX = "delay_alarm:";
    @Override
    protected void doExecute(ShardingContext shardingContext) {
        delayAlarmJobHandler();
    }

    public void delayAlarmJobHandler() {
        long startTime = System.currentTimeMillis();
        log.info("通用延迟告警定时任务开始执行");

        try {
            // 获取所有启用延迟告警的告警类型
            // 获取所有启用的告警类型配置
            List<DelayAlarmTypeConfig> enabledConfigs = delayAlarmTypeConfigMapper.selectList(
                    new LambdaQueryWrapper<DelayAlarmTypeConfig>()
                            .eq(DelayAlarmTypeConfig::getIsOpen, true));
//            List<Integer> enabledAlarmIds = getEnabledAlarmIds();
            if (enabledConfigs.isEmpty()) {
                log.info("当前没有启用延迟告警的配置");
                return;
            }

            log.info("发现{}个启用延迟告警的告警", enabledConfigs.size());

            // 并发处理各个告警类型
            List<CompletableFuture<Void>> futures = enabledConfigs.stream()
                .map(config -> CompletableFuture.runAsync(() ->
                    processDelayAlarmByType(config.getAlarmId(),config.getType()), delayQueueAlarmExecutor))
                .collect(Collectors.toList());

            // 等待所有任务完成
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        } catch (Exception e) {
            log.error("通用延迟告警定时任务执行异常", e);
        } finally {
            long endTime = System.currentTimeMillis();
            log.info("通用延迟告警定时任务执行完成，耗时={}ms", endTime - startTime);
        }
    }

    /**
     * 处理指定告警类型的延迟告警
     */
    private void processDelayAlarmByType(Integer alarmId,Integer machineType) {
        String queueKey = QUEUE_KEY_PREFIX + alarmId+":"+machineType;
        
        try {
            log.info("开始处理告警类型{}的延迟队列", alarmId);
            
            // 获取告警处理器
            AlarmHandler handler = findAlarmHandler(alarmId);
            if (handler == null) {
                log.warn("未找到告警类型{}的处理器，清理无法处理的告警", alarmId);
                pipelineHelper.cleanExpiredAlarms(queueKey, System.currentTimeMillis());
                return;
            }
            
            int roundCount = 0;
            long processedCount = 0;
            long currentTime = System.currentTimeMillis();

            while (true) {
                roundCount++;
                // 使用累计的处理数量作为偏移量
                Set<String> expiredAlarms = pipelineHelper.batchGetExpiredAlarms(
                    queueKey, currentTime, processedCount, MAX_FETCH_SIZE);
                if (CollectionUtils.isEmpty(expiredAlarms)) {
                    log.debug("告警类型{}第{}轮处理完成，无更多到期告警", alarmId, roundCount);
                    break;
                }
                int batchSize = expiredAlarms.size();
                processedCount += batchSize;
                log.info("告警类型{}第{}轮处理，获取到{}条到期告警，累计处理{}条", 
                    alarmId, roundCount, batchSize, processedCount);
                
                // 解析告警信息
                List<DelayAlarmInfo> alarmInfos = parseAlarmInfos(expiredAlarms);
                if (!alarmInfos.isEmpty()) {
                    // 分批异步处理
                    List<List<DelayAlarmInfo>> batches = splitIntoBatches(alarmInfos, BATCH_SIZE);
                    // 等待当前轮次的所有批次处理完成
                    CompletableFuture.allOf(batches.stream()
                            .map(batch -> CompletableFuture.runAsync(() ->
                                    processBatch(alarmId, batch, handler, queueKey), delayQueueAlarmExecutor)).toArray(CompletableFuture[]::new)).join();
                }
                
                // 如果这批告警数量小于MAX_FETCH_SIZE，说明队列已经处理完成
                if (batchSize < MAX_FETCH_SIZE) {
                    log.info("告警类型{}队列处理完成，共{}轮处理，累计处理{}条告警", 
                        alarmId, roundCount, processedCount);
                    break;
                }
                
                // 避免死循环，设置最大轮次限制
                if (roundCount >= 100) {
                    log.warn("告警类型{}处理轮次达到上限{}，停止处理，累计处理{}条告警", 
                        alarmId, roundCount, processedCount);
                    break;
                }
            }
            
        } catch (Exception e) {
            log.error("处理告警类型{}的延迟队列异常", alarmId, e);
        }
    }

    /**
     * 处理单个批次
     */
    private void processBatch(Integer alarmId, List<DelayAlarmInfo> batch, 
                            AlarmHandler handler, String queueKey) {
        try {
            // 批量获取车辆状态
            List<String> imeis = batch.stream()
                .map(DelayAlarmInfo::getImei)
                .distinct()
                .collect(Collectors.toList());
            List<Long> delayAlarmCarConfigIds = batch.stream()
                    .map(DelayAlarmInfo::getDelayAlarmCarConfigId)
                    .distinct()
                    .collect(Collectors.toList());
            
//            List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(carIds, 0);
//            Map<Long, CarStatusDto> statusMap = carStatuses.stream()
//                .collect(Collectors.toMap(CarStatusDto::getCarId, status -> status));
            Map<String, MonitorStatusVo> statusMap = carStatusService.getCarStatusVoMap(imeis, 0);

            // 批量获取车辆配置
//            List<DelayAlarmCarConfig> carConfigs = getCarConfigsByCarIds(carIds, alarmId);
            List<DelayAlarmCarConfig> carConfigs = carConfigMapper.selectList(new
                    LambdaQueryWrapper<DelayAlarmCarConfig>()
                    .in(DelayAlarmCarConfig::getId, delayAlarmCarConfigIds));
            Map<Long, DelayAlarmCarConfig> configMap = carConfigs.stream()
                .collect(Collectors.toMap(DelayAlarmCarConfig::getCarId, config -> config));

            // 处理结果收集
            List<DelayAlarmCarConfig> configsToUpdate = new ArrayList<>();
            List<String> alarmsToRemove = new ArrayList<>();

            // 处理每个告警
            for (DelayAlarmInfo alarmInfo : batch) {
                MonitorStatusVo status= null;
                DelayAlarmCarConfig config = null;
                try {
                     status = statusMap.get(alarmInfo.getImei());
                     config = configMap.get(alarmInfo.getCarId());
                    //无状态、配置不存在，或者已经推送过，直接移除告警
                    if (status == null || config == null || config.getIsPushed()) {
                        log.warn("车辆{}状态或配置不存在，移除告警", alarmInfo.getCarId());
                        alarmsToRemove.add(JSON.toJSONString(alarmInfo));
                        continue;
                    }
                    //这里可以判断一下告警配置是否存在，避免因为中途一直开关开关报警设置导致的重复推送（未做，不是必要）
                    // 判断是否应该触发告警
                    if (handler.shouldTriggerAlarm(config, status)) {
                        // 触发告警
                        triggerAlarm(alarmInfo, status);
                        handler.handlerCompleteQueue(alarmInfo, status, config);
                        configsToUpdate.add(config);
                        // 从队列中移除
                        alarmsToRemove.add(JSON.toJSONString(alarmInfo));
                        //---------等待下一次普通告警定时任务去发现该延迟配置已经推送过且配置发生变更，就会去重置状态降级会普通告警--------------
                        log.debug("成功处理延迟告警：carId={}, alarmId={}, imei={}", 
                                alarmInfo.getCarId(), alarmId, alarmInfo.getImei());
                    } else {
                        /*
                         说明：如果满足，比如在离线的时候，20分的时候配置了30分钟，50分触发告警判断，如果满足，说明20分-30分这段时间是一直离线的
                              如果不满足，说明中途状态发生变更，30分的时候上线了，那么50分的时候就处罚不了告警，删除该队列，降级为普通告警，让他一直判断下去就行
                         */
                        //不满足，说明中途状态发生变更，需要更新配置,降级为普通告警
                        DelayAlarmCarConfig delayAlarmCarConfig = handler.handlerUnQueue(alarmInfo, status, config);
                        if (delayAlarmCarConfig != null){
                            configsToUpdate.add(delayAlarmCarConfig);
                        }
                        //删除队列
                        alarmsToRemove.add(JSON.toJSONString(alarmInfo));


                        log.debug("车辆{}不满足告警条件，重新计算延迟时间", alarmInfo.getCarId());
                    }
                    
                } catch (Exception e) {
                    //就算异常也要更新状态，不然会导致配置失效，不会降级为普通告警
                    handler.handlerCompleteQueue(alarmInfo, status, config);
                    configsToUpdate.add(config);
                    alarmsToRemove.add(JSON.toJSONString(alarmInfo));
                    log.error("处理车辆{}延迟告警异常：{}", alarmInfo.getCarId(), alarmInfo, e);
                }
            }

            // 批量执行Redis操作
            if (!alarmsToRemove.isEmpty()) {
                pipelineHelper.batchRemoveAlarms(queueKey, alarmsToRemove);
            }

            // 批量更新数据库配置
            if (!configsToUpdate.isEmpty()) {
                batchUpdateCarConfigs(configsToUpdate);
            }

        } catch (Exception e) {
            log.error("处理批次异常", e);
        }
    }

    /**
     * 批量更新车辆配置
     */
    private void batchUpdateCarConfigs(List<DelayAlarmCarConfig> configs) {
        if (CollectionUtils.isEmpty(configs)) {
            return;
        }
        try {
            carConfigMapper.updateBatchSomeColumnById(configs);
            log.debug("批量更新车辆配置完成，数量：{}", configs.size());
        } catch (Exception e) {
            log.error("批量更新车辆配置异常", e);
        }
    }

    /**
     * 触发告警
     */
    private void triggerAlarm(DelayAlarmInfo alarmInfo, MonitorStatusVo status) {
        try {
            // 发送告警
            delayAlarmService.sendAlarmImmediately(alarmInfo);
            log.info("成功触发延迟告警：carId={}, alarmId={}, imei={}", 
                    alarmInfo.getCarId(), alarmInfo.getAlarmId(), alarmInfo.getImei());
        } catch (Exception e) {
            log.error("触发延迟告警失败：{}", alarmInfo, e);
            throw e;
        }
    }

    /**
     * 解析告警信息
     */
    private List<DelayAlarmInfo> parseAlarmInfos(Set<String> expiredAlarms) {
        List<DelayAlarmInfo> alarmInfos = new ArrayList<>();
        for (String alarmInfoJson : expiredAlarms) {
            try {
                DelayAlarmInfo alarmInfo = JSON.parseObject(alarmInfoJson, DelayAlarmInfo.class);
                alarmInfos.add(alarmInfo);
            } catch (Exception e) {
                log.error("解析告警信息异常：{}", alarmInfoJson, e);
            }
        }
        return alarmInfos;
    }

    /**
     * 获取车辆配置
     */
    private List<DelayAlarmCarConfig> getCarConfigsByCarIds(List<Long> carIds, Integer alarmId) {
        try {
            return carConfigMapper.selectByCarIdsAndAlarmId(carIds, alarmId);
        } catch (Exception e) {
            log.error("获取车辆配置异常：carIds={}, alarmId={}", carIds, alarmId, e);
            return new ArrayList<>();
        }
    }

    /**
     * 获取启用延迟告警的告警类型列表
     */
    private List<Integer> getEnabledAlarmIds() {
        try {
            return configMapper.selectDistinctAlarmIds();
        } catch (Exception e) {
            log.error("获取启用延迟告警的告警类型列表异常", e);
            return new ArrayList<>();
        }
    }

    /**
     * 查找支持指定告警类型的处理器
     */
    private AlarmHandler findAlarmHandler(Integer alarmId) {
        if (CollectionUtils.isEmpty(alarmHandlers)) {
            return null;
        }
        
        for (AlarmHandler handler : alarmHandlers) {
            if (handler.support(alarmId)) {
                return handler;
            }
        }
        return null;
    }

    /**
     * 将列表分割成批次
     */
    private <T> List<List<T>> splitIntoBatches(List<T> list, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            batches.add(list.subList(i, Math.min(i + batchSize, list.size())));
        }
        return batches;
    }


}
