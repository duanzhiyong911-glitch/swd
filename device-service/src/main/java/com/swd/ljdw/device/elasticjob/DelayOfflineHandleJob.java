package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONArray;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.device.convertor.CarConvertor;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.pojo.LastPosDto;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.mapper.core.LastPositionDao;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * @Description 延时离线设备的状态处理
 * @Author ZCone
 * @Since 2023/8/7 9:46
 */
@Slf4j
@Component
@CustomJob(cron = "0 */1 * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class DelayOfflineHandleJob extends BaseSimpleJob {

    private static final String EXPERIENCE_IMEI_PREFIX = "96933";

    @Autowired
    private RedisService redisService;

    @Autowired
    private MQProducer mQProducer;

    @Autowired
    private LastPositionDao lastPositionDao;

    @Autowired
    private Executor delayOfflineAsyncExecutor;

    /**
     * 最大间隔天数
     */
    @Value("${job.offline-scan-max-period-days:2}")
    private Integer maxScanPeriodDays;

    /**
     * 最小间隔分钟数
     */
    @Value("${job.offline-scan-min-period-minutes:60}")
    private Integer minScanPeriodMinutes;

    /**
     * 定时任务执行次数，每执行一次加1，增到60后，重置为1
     */
    private Integer exeCount = 1;

    /**
     * utc时区
     */
    private String TIME_ZONE_GMT = "GMT";


    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        lastPosDelayOfflineHandle();
        long end = System.currentTimeMillis();
        log.info("延时离线设备的状态处理！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 根据lastPost新延迟离线方法
     */
    private void lastPosDelayOfflineHandle() {
        //查询更新时间60分钟内imei号仍在线的设备:UTC时间.目前最长时间是60分钟，
        //查询小于60分钟并且在线的设备
        List<LastPosDto> lastPosDtoList = getLastPosition();
        if (CollUtil.isEmpty(lastPosDtoList)) {
            log.warn("离线判断定时任务没有扫描到任何位置记录");
            return;
        }
        lastPosDtoList = lastPosDtoList.stream()
                .filter(v -> !StringUtils.startsWith(v.getImei(), EXPERIENCE_IMEI_PREFIX))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(lastPosDtoList)) {
            log.warn("离线判断定时任务没有扫描到任何位置记录");
            return;
        }
        int internel = 100;
        List<List<LastPosDto>> split = ListUtil.split(lastPosDtoList, internel);
        log.info("离线判断定时任务本次扫描到{}位置记录， 分{}批执行离线判定", lastPosDtoList.size(), split.size());
        List<CompletableFuture<Void>> list = new ArrayList<>();
        for (List<LastPosDto> lastPosDtos : split) {
            CompletableFuture<Void> voidCompletableFuture = CompletableFuture.runAsync(
                    () -> doDelayOffline(lastPosDtos),
                    delayOfflineAsyncExecutor
            );
            list.add(voidCompletableFuture);
        }
        if (CollUtil.isNotEmpty(list)) {
            CompletableFuture[] completableFutures = new CompletableFuture[list.size()];
            CompletableFuture[] array = list.toArray(completableFutures);
            CompletableFuture<Void> voidCompletableFuture = CompletableFuture.allOf(array);
            try {
                voidCompletableFuture.get();
            } catch (InterruptedException | ExecutionException e) {
                log.error("延迟离线执行出错！", e);
            }
        }

    }

    private void doDelayOffline(List<LastPosDto> lastPosDtoList) {
        ArrayList<String> delImeiList = new ArrayList<>();
        for (LastPosDto lastPosDto : lastPosDtoList) {
            String imei = lastPosDto.getImei();
            try {
                long offlineTimeLong = System.currentTimeMillis();

                //删除连接
                List<String> hashKeys = new ArrayList<>();
                hashKeys.add(RedisConstant.REDIS_TER_GATE_QUEUE);
                hashKeys.add(RedisConstant.REDIS_TER_TYPE);
                hashKeys.add(RedisConstant.REDIS_TER_LAST_PKGDT);

                Map<String, String> resMap = redisService.multiGet(RedisUtil.getTerHashId(imei), hashKeys);
                String type = resMap.get(RedisConstant.REDIS_TER_TYPE);
                String queueKey = resMap.get(RedisConstant.REDIS_TER_GATE_QUEUE);
                //设备已删除；删除在线设备重新导入且未上线；设备从新网关转移到旧网关
                if (StringUtil.isBlank(type) || StringUtil.isBlank(queueKey) || queueKey.startsWith("single.")) {
                    //20231120 先设置离线
                    log.info("imei={}延迟离线处理设置online为0", imei);
                    redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ONLINE, "0");
                    delImeiList.add(lastPosDto.getImei());
                    log.warn("imei={}删除离线处理，redis数据={}", imei, resMap);
                    continue;
                }
                long pkgTimeLong = Long.parseLong(resMap.get(RedisConstant.REDIS_TER_LAST_PKGDT));
                String[] types = type.split(",");
                //防止越界异常
                if (types.length < 1) {
                    continue;
                }

                boolean wireless = Integer.parseInt(types[1]) == 1;

                long newOfflineTime = 0;

                if (wireless) {
                    newOfflineTime = pkgTimeLong + 30 * 60000;
                } else {
                    newOfflineTime = pkgTimeLong + 10 * 60000;
                }

                // 根据开关设置值做离线判定
                int offLineSwitchValue = getOffLineSwitchValue(imei);
                if (offLineSwitchValue > 0) {
                    newOfflineTime = pkgTimeLong + offLineSwitchValue * 60000;
                }
                //offlineTimeLong:当前utc+ 8时间
                //newOfflineTime :最后定位时间，redis中拿的,也是utc+8时间。网关会更新
                long intervalMins = newOfflineTime - offlineTimeLong;
                //更新延迟处理时间
                if (intervalMins > 0) {
                    continue;
                }
                //20231120 先设置离线
                log.info("imei={}延迟离线处理设置online为0", imei);
                redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ONLINE, "0");
                MqMsg<Car> mqMsg = new MqMsg<>();
                Car car = new Car();
                car.setImei(imei);
                mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_DELAY_OFFLINE_TER);
                mqMsg.setData(car);
                mQProducer.sendDataToGatewayMsgQueue(queueKey, JSONArray.toJSONString(mqMsg));
                // 极端情况仍可能出现在线离线状态维护时序混乱
                mQProducer.sendOfflineMsg(CarConvertor.INSTANCE.saveDtoFromPo(car));
                log.info("imei={}延迟离线处理发送MQ完成", imei);
            } catch (Exception e) {
                log.error("离线处理异常,imei号为：{}，异常为：{}", imei, e.getMessage());
            }
        }
        if (CollUtil.isNotEmpty(delImeiList)) {
            //删除设备统一更新成离线
            lastPositionDao.updateOnlineByImeiList(delImeiList);
        }
    }

    /**
     * 获取设备的最后点位数据
     * 平时每次都只获取最近1个小时的数据，累计每59次后，执行一次获取最近两天记录
     *
     * @return 设备的最后点位数据
     */
    List<LastPosDto> getLastPosition() {
        return lastPositionDao.selectLastOnlineImei(null);
    }

    private int getOffLineSwitchValue(String imei) {
        String carSwitchesString = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);

        List<CarAlarmSwitch> carAlarmSwitchList;
        if (StringUtil.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
            //用户自定义值
            for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitchList) {
                if (Objects.equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT, carAlarmSwitch.getType())
                        && CharSequenceUtil.isNotEmpty(carAlarmSwitch.getValue())) {
                    return Integer.parseInt(carAlarmSwitch.getValue());
                }
            }
        }
        return 0;
    }
}
