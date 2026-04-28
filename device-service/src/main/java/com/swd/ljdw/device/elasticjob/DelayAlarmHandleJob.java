package com.swd.ljdw.device.elasticjob;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.mapper.core.DelayAlarmTypeConfigMapper;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;
import com.swd.ljdw.device.service.dealyAlarm.DelayAlarmService;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmTypeConfig;
import com.swd.ljdw.device.service.dealyAlarm.handler.AlarmHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * @author xJh
 * @date 2025/7/3
 * 通用延迟告警处理定时任务
 **/
@Slf4j
@Component
@RequiredArgsConstructor
@CustomJob(cron = "0 */1 * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class DelayAlarmHandleJob  extends BaseSimpleJob{

    private final DelayAlarmService delayAlarmService;

    private final CarStatusService carStatusService;

    private final Executor delayAlarmExecutor;

    private final List<AlarmHandler> alarmHandlers;

    private final DelayAlarmTypeConfigMapper delayAlarmTypeConfigMapper;

    // 批处理大小
    private static final int BATCH_SIZE = 500;
    
    // 时间格式化器
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        handleAllAlarms();
    }
//
    /**
     * 主要的告警处理方法
     */
    public void handleAllAlarms() {
        long startTime = System.currentTimeMillis();

        try {
            log.info("通用延迟告警处理任务开始执行");

            // 获取所有启用的告警类型配置
            List<DelayAlarmTypeConfig> enabledConfigs = delayAlarmTypeConfigMapper.selectList(
                    new LambdaQueryWrapper<DelayAlarmTypeConfig>()
                            .eq(DelayAlarmTypeConfig::getIsOpen, true));

            if (CollectionUtils.isEmpty(enabledConfigs)) {
                log.info("当前没有启用延迟告警的告警类型配置");
                return;
            }

            List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (DelayAlarmTypeConfig config : enabledConfigs) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() ->
                    processAlarmByConfig(config), delayAlarmExecutor);
                futures.add(future);
            }

            // 等待所有任务完成
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        } catch (Exception e) {
            log.error("通用延迟告警处理任务执行异常", e);
        } finally {
            long endTime = System.currentTimeMillis();
            log.info("通用延迟告警处理任务执行完成，耗时={}ms", endTime - startTime);
        }
    }

    /**
     * 处理指定告警配置
     */
    private void processAlarmByConfig(DelayAlarmTypeConfig typeConfig) {
        try {
            log.info("开始处理告警配置：告警类型={}, 设备型号={}", typeConfig.getAlarmId(), typeConfig.getType());

            int offset = 0;
            int totalProcessed = 0;
            List<CompletableFuture<Void>> batchFutures = new ArrayList<>();

            while (true) {
                // 1. 分页获取车辆配置
                List<DelayAlarmCarConfig> carConfigs = delayAlarmService.getCarConfigsByTypeConfigIdWithPage(
                        typeConfig.getId(), offset, BATCH_SIZE);

                if (CollectionUtils.isEmpty(carConfigs)) {
                    if (offset == 0) {
                        log.info("告警配置{}没有配置的车辆", typeConfig.getId());
                    }
                    break;
                }

                // 2. 过滤掉value=0的设备（离线告警）
                if (typeConfig.getAlarmId().equals(AlarmTypeConstant.ALARM_TYPE_OFFLINE)){
                    carConfigs = carConfigs.stream()
                            .filter(config -> config.getValue() != null && config.getValue() > 0)
                            .collect(Collectors.toList());
                }

                if (!CollectionUtils.isEmpty(carConfigs)) {
                    // 3. 异步处理当前批次
                    final List<DelayAlarmCarConfig> finalCarConfigs = carConfigs;
                    CompletableFuture<Void> future = CompletableFuture.runAsync(() ->
                        processBatch(typeConfig.getAlarmId(), typeConfig.getSwitchAlarmTypeId(), typeConfig.getType(), finalCarConfigs), delayAlarmExecutor);
                    batchFutures.add(future);
                    totalProcessed += carConfigs.size();
                }

                // 4. 如果返回的数据量小于BATCH_SIZE，说明已经是最后一页
                if (carConfigs.size() < BATCH_SIZE) {
                    break;
                }

                offset += BATCH_SIZE;
            }

            log.info("告警配置{}需要处理{}个批次，共{}辆车", typeConfig.getId(), batchFutures.size(), totalProcessed);

            // 等待所有批次处理完成
            if (!batchFutures.isEmpty()) {
                CompletableFuture.allOf(batchFutures.toArray(new CompletableFuture[0])).join();
            }

            log.info("告警配置{}处理完成", typeConfig.getId());

        } catch (Exception e) {
            log.error("处理告警配置{}时发生异常", typeConfig.getId(), e);
        }
    }

    /**
     * 处理一批设备
     */
    private void processBatch(Integer alarmId,Integer switchTypeId, Integer machineType, List<DelayAlarmCarConfig> batch) {
        try {
            // 获取车辆ID列表
            List<String> imeis = batch.stream()
                    .map(DelayAlarmCarConfig::getImei)
                    .collect(Collectors.toList());
            // 获取设备状态
//            List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(carIds, 0);

//            Map<Long, CarStatusDto> statusMap = carStatuses.stream()
//                    .collect(Collectors.toMap(CarStatusDto::getCarId, status -> status));

            Map<String, MonitorStatusVo> statusMap = carStatusService.getCarStatusVoMap(imeis, 0);

            // 获取告警处理器
            AlarmHandler handler = findAlarmHandler(alarmId);
            if (handler == null) {
                log.warn("未找到告警类型{}的处理器", alarmId);
                return;
            }
            // 批量更新
            List<DelayAlarmCarConfig> updatedBatch = new ArrayList<>();
            for (DelayAlarmCarConfig config : batch) {
                // 把需要延迟推送的配置（pushDelayStatus=0），推到延迟推送队列中,addToDelayAlarmQueue，并更新状态（pushDelayStatus=1）放到updatedBatch，然后直接跳到一下循环
                if(config.getPushDelayStatus()==0){
                    DelayAlarmInfo alarmInfo = DelayAlarmInfo.builder()
                            .carId(config.getCarId())
                            .imei(config.getImei())
                            .alarmId(alarmId)
                            .switchTypeId(switchTypeId)
                            .machineType(machineType)
                            .delayMinutes(config.getValue())
                            .pushStatus(config.getPushStatus())
                            .isPushed(config.getIsPushed())
                            .delayAlarmCarConfigId(config.getId())
                            //当前时间
                            .triggerTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()))
                            .build();
                    alarmInfo.calculateAlarmTime();
                    //如果要避免因为处理缓慢导致的重复推送，则需要判断队列中是否已经存在相同的告警信息
                    delayAlarmService.addToDelayAlarmQueue(alarmInfo);
                    config.setPushDelayStatus(1);
                    config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
                    updatedBatch.add(config);
                    continue;
                }
                //处于已经推送但还没有被消费的
                if (config.getPushDelayStatus()==1&&!config.getIsPushed()){
                    // 这里如果 延迟任务那里消费失败没有更新ispushed状态，会导致这里一直跳过，配置不会被更新 (需要重新关闭告警再打开告警）
                    // 应该设计做兜底处理 （判断配置配置的更新时间+延迟时间>当前时间，则降级为普通告警)
                    continue;
                }
                try {
                    MonitorStatusVo status = statusMap.get(config.getImei());
                    if (status == null) {
                        //说明无设备状态(含未激活），直接过滤
                        continue;
                    }
                    //  针对已经发送过的告警，如果已经推送过且状态发生变更，更新配置，然后跳过（包含普通配置和延迟配置）
                    boolean statusChanged = handler.isStatusChanged(status, config);
                    if (statusChanged){
                        updatedBatch.add(config);
                        continue;
                    }
                    // 判断是否需要告警
                    if (handler.shouldTriggerAlarm(config, status)) {
                        //判断是否需要推送 : （不同的告警类型 判断的方式不一样）
                        //1 需要推送且更新 2:无需推送
                      Boolean sta =  handler.shouldSendAlarm(config, status);
                      if (sta){
                          triggerAlarm(alarmId,switchTypeId, machineType, config, status);
                          updatedBatch.add(config);
                      }

                    }
                } catch (Exception e) {
                    log.error("处理车辆{}告警时发生异常", config.getCarId(), e);
                }
            }
            //批量更新告警处理状态。
            if (!updatedBatch.isEmpty()){
                delayAlarmService.batchUpdateCarConfigs(updatedBatch);
            }

        } catch (Exception e) {
            //TODO 如果查找车辆抛出的异常，应该跳过
            log.error("处理批次告警时发生异常", e);
        }
    }

    /**
     * 触发告警
     */
    private void triggerAlarm(Integer alarmId,Integer switchTypeId, Integer machineType, DelayAlarmCarConfig config, MonitorStatusVo status) {
        try {
            // 构造告警信息
            DelayAlarmInfo alarmInfo = DelayAlarmInfo.builder()
                    .carId(config.getCarId())
                    .imei(config.getImei())
                    .alarmId(alarmId)
                    .switchTypeId(switchTypeId)
                    .machineType(machineType)
                    //因为这里是立即推送，设置0分钟延迟
                    .delayMinutes(0)
                    .triggerTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()))
                    .build();
            // 计算告警时间
            alarmInfo.calculateAlarmTime();
            // 发送告警
            delayAlarmService.sendAlarmImmediately(alarmInfo);
            log.info("成功触发告警：carId={}, alarmId={}, imei={}",
                    config.getCarId(), alarmId, config.getImei());

        } catch (Exception e) {
            log.error("触发告警时发生异常：carId={}, alarmId={}",
                    config.getCarId(), alarmId, e);
        }
    }



    /**
     * 查找支持指定告警类型的处理器
     */
    private AlarmHandler findAlarmHandler(Integer alarmId) {
        for (AlarmHandler handler : alarmHandlers) {
            if (handler.support(alarmId)) {
                return handler;
            }
        }
        return null;
    }





}
