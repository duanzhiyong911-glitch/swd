package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.entity.dto.mq.LabelPointHistoryDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.LabelAlarmSwitch;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.service.TemperatureHumidityAlarmService;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.LabelConstant;
import com.swd.ljdw.commons.constant.MachineAlarmSwitch;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CountDownLatch;

/**
 * @Description LabelTemperaturePlatformAlarmProducer
 * @Author wangyi
 * @Date 2024-08-01
 */
@Slf4j
@Component
public class LabelTemperaturePlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    @Autowired
    private ThreadPoolTaskExecutor alarmAsyncExecutor;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ConsumerConfig consumerConfig;

    @Autowired
    private TemperatureHumidityAlarmService temperatureHumidityAlarmService;
    
    
    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        // 子标签报警开关打开，且有子标签有效数据
        return alarmSwitchShouldBeOpen(MachineAlarmSwitch.ALARM_SWITCH_LABEL_TEMPERATURE, carAlarmSwitchMap) && CollUtil.isNotEmpty(position.getLabelPointHistoryList());
    }
    
    /**
     * 处理方法，无需处理或没有生成告警返回null
     *
     * @param prePosition       上次定位
     * @param position          当前定位
     * @param carAlarmSwitchMap 设备告警开关
     * @param alarmTime         告警时间
     * @param lastAlarmsTime    上次告警时间集合
     * @return 告警
     */
    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime){
        String imei = position.getImei();
        List<LabelPointHistoryDto> labelPointHistoryList = position.getLabelPointHistoryList();
        log.info("imei = {}, 开始子标签温度报警判定, 需要判定的子标签为: {}", imei, labelPointHistoryList);
        List<String> labelAlarmList = Collections.synchronizedList(new ArrayList<>());
        
        // 使用线程池，异步处理子标签温度
        CountDownLatch latch = new CountDownLatch(labelPointHistoryList.size());
        for (LabelPointHistoryDto labelPointHistory : labelPointHistoryList) {
            alarmAsyncExecutor.submit(() -> {
                try {
                    this.produceLabelAlarm(imei, labelPointHistory, labelAlarmList);
                } catch (Exception e) {
                    log.error("imei = {}, 解析子标签温度报警发生错误: {}", imei, e);
                } finally {
                    latch.countDown();
                }
            });
        }
        try {
            // 等待所有子标签温度处理完成
            latch.await();
        } catch (InterruptedException e) {
            log.error("imei = {}, 解析子标签温度报警发生错误: {}", imei, e);
            Thread.currentThread().interrupt();
        }
        // 去除子标签温度集合，避免储存至redis
        position.setLabelPointHistoryList(null);

        log.info("imei = {}, 子标签温度报警判定结束, 告警结果为: {}", imei, labelAlarmList);
        return CollUtil.isNotEmpty(labelAlarmList)
                ? String.join(":", labelAlarmList)
                : PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }
    
    /**
     * 处理子标签温度报警
     * @param labelPointHistory 子标签有效温度值
     * @param labelAlarmList 输出告警集合
     */
    private void produceLabelAlarm(String imei, LabelPointHistoryDto labelPointHistory, List<String> labelAlarmList) {
        // 获取redis中记载的最新温度点位
        String pointJson = labelPointHistory.getPrePoint();
        if (StringUtils.isNotBlank(pointJson)) {
            // 校验传入的点位是否旧数据
            LabelPointHistoryDto prePoint = JSON.parseObject(pointJson, LabelPointHistoryDto.class);
            if (StringUtils.isNotBlank(prePoint.getPointDt()) && DateTimeUtil.diffSeconds(labelPointHistory.getPointDt(), prePoint.getPointDt()) <= 0) {
                log.info("imei = {}, 点位为旧数据,无需判断报警, tagId = {}, pointDt = {}", imei, labelPointHistory.getTagId(), labelPointHistory.getPointDt());
                return;
            }
        }
        
        // 获取redis中记载的标签温度报警
        String labelAlarmSwitchJson = redisService.get(RedisConstant.LABEL_HEAD + labelPointHistory.getTagId(), RedisConstant.LABEL_ALARM_SWITCH_HEAD);
        if (StringUtils.isEmpty(labelAlarmSwitchJson)) {
            log.info("imei = {}, 标签温度报警开关为空, tagId = {}", imei, labelPointHistory.getTagId());
            return;
        }
        JSONObject labelAlarmSwitchObj = JSON.parseObject(labelAlarmSwitchJson);
        
        // 获取子标签温度报警开关
        LabelAlarmSwitch highAlarmSwitch = labelAlarmSwitchObj.getObject(RedisConstant.LABEL_HIGH_TEMPERATURE_SWITCH, LabelAlarmSwitch.class);
        this.processAlarm(imei, highAlarmSwitch, labelPointHistory, labelAlarmList, AlarmTypeConstant.LABEL_TEMPERATURE_HIGH);
        LabelAlarmSwitch lowAlarmSwitch = labelAlarmSwitchObj.getObject(RedisConstant.LABEL_LOW_TEMPERATURE_SWITCH, LabelAlarmSwitch.class);
        this.processAlarm(imei, lowAlarmSwitch, labelPointHistory, labelAlarmList, AlarmTypeConstant.LABEL_TEMPERATURE_LOW);
    }
    
    /**
     * 校验报警状态
     * @param imei imei号
     * @param labelAlarmSwitch 子标签温度报警开关
     * @param labelPointHistory 子标签有效温度值
     * @param labelAlarmList 输出的报警集合
     * @param alarmTypeId 报警类型
     */
    private void processAlarm(String imei, LabelAlarmSwitch labelAlarmSwitch, LabelPointHistoryDto labelPointHistory, List<String> labelAlarmList, int alarmTypeId) {
        // 开关关闭直接返回
        if (labelAlarmSwitch.getIsOpen().equals(0)) {
            return;
        }
        Integer curTemp = labelPointHistory.getTemperature();
        String tagId = labelPointHistory.getTagId();
        String redisKey = RedisConstant.LABEL_ALARM_HEAD + tagId + "#" + alarmTypeId;
        String pointDt = labelPointHistory.getPointDt();
        String status = alarmTypeId == AlarmTypeConstant.LABEL_TEMPERATURE_HIGH ? "高" : "低";
        
        // 判断是否超温
        boolean isEffectiveExceed = this.isEffectiveExceed(curTemp, labelAlarmSwitch.getValue(), labelAlarmSwitch.getType());
        log.info("imei = {}, 当前标签{}{}超{}温", imei, tagId, isEffectiveExceed ? "已" : "未", status);
        
        // 获取redis中的超温标记
        Map<String, String> labelAlarmMarkers = redisService.getAll(redisKey);
        boolean isOvering = CollUtil.isNotEmpty(labelAlarmMarkers);
        log.info("imei = {}, 当前标签{}{}处于超{}温状态", imei, tagId, isOvering ? "已" : "未", status);
        
        if (!isOvering) {
            if (!isEffectiveExceed) {
                // 未在报警中，且未满足超温，直接返回
                return;
            }
            log.info("imei = {}, 当前标签{}第一次进入超{}温状态, 储存超温标记", imei, tagId, status);
            // 满足报警条件，则添加入记录
            redisService.set(redisKey, RedisConstant.LABEL_OVER_START_TIME, pointDt);
            return;
        }
        
        // 获取是否已报警标记
        boolean isAlarmed = StringUtils.isNotBlank(labelAlarmMarkers.get(RedisConstant.LABEL_ALARM_FLAG));
        
        String startPointDt = labelAlarmMarkers.get(RedisConstant.LABEL_OVER_START_TIME);
        String redisId = labelAlarmMarkers.get(RedisConstant.LABEL_START_ID_FLAG);
        if (startPointDt == null) {
            log.info("imei = {}, 当前标签{}超{}温记录有误,删除缓存记录");
            redisService.del(redisKey);
        }
        // 正在超温中，则检测是否达到报警要求
        boolean shouldAlarm = this.checkAlarmTime(labelAlarmSwitch.getDuration(), pointDt, startPointDt);
        
        // 当前是超温，检测是否需要报警
        if (shouldAlarm && !isAlarmed && isEffectiveExceed) {
            // 增加报警标记入list
            log.info("imei = {}, 当前标签{}进入超{}温状态, 超过阈值{}℃, 当前时间{}, 超过缓冲时间{}, 产生报警"
                    , imei, tagId, status, labelAlarmSwitch.getValue() / 100, DateTimeUtil.diffSeconds(pointDt, startPointDt) / 60, labelAlarmSwitch.getDuration() / 60);
            String labelId = redisService.get(RedisConstant.LABEL_HEAD + tagId, RedisConstant.LABEL_ID);
            if (labelId == null) {
                labelId = "-2";
            }
            labelAlarmList.add(alarmTypeId + LabelConstant.ALARM_VALUE_SPLIT_CHAR + labelId);
            Long id = temperatureHumidityAlarmService.saveStartAlarm(imei, startPointDt, labelPointHistory, alarmTypeId);
            if (id == null) {
                redisService.del(redisKey);
                return;
            }
            Map<String, String> params = new HashMap<>();
            params.put(RedisConstant.LABEL_ALARM_FLAG, "" + alarmTypeId);
            params.put(RedisConstant.LABEL_START_ID_FLAG, id.toString());
            // 增加redis报警标记
            redisService.setAll(redisKey, params);
        }
        
        if (!isEffectiveExceed) {
            // 如果已经出报警，则保存入库，清除报警缓存
            redisService.del(redisKey);
            // 达到报警要求则保存入库，未达到要求，则清除报警记录
            if (redisId == null) {
                log.error("id为空，无法保存结束点入库");
                return;
            }
            if (isAlarmed) {
                temperatureHumidityAlarmService.saveEndAlarm(Long.parseLong(redisId), labelPointHistory.getPointDt());
                log.info("imei = {}, 当前标签{}已恢复正常温度，保存结束点入库", imei, tagId);
                return;
            }
            log.info("imei = {}, 当前标签{}已恢复正常温度，未达到报警要求, 删除报警记录", imei, tagId);
        }
    }
    
    /**
     * 检查是否超过用户设定的缓冲时长
     * @param duration 用户设置的缓冲时长
     * @param curPointDt 当前点位时间
     * @param startPointDt 开始超温点位时间
     * @return
     */
    private boolean checkAlarmTime(Long duration, String curPointDt, String startPointDt) {
        long curDuration = DateTimeUtil.diffSeconds(curPointDt, startPointDt);
        return curDuration >= duration
                // && curDuration <= consumerConfig.getTemperatureHighLimitTime()
                && curDuration >= consumerConfig.getTemperatureLowLimitTime();
    }
    
    /**
     * 判断是否超出报警阈值
     * @param curTemp 当前温度
     * @param value 报警阈值
     * @param type 报警类型
     * @return 是否超出
     */
    private boolean isEffectiveExceed(Integer curTemp, Integer value, Integer type) {
        return type.equals(1)
                ? curTemp >= value && curTemp <= consumerConfig.getTemperatureHighLimit()
                : type.equals(2) && curTemp <= value && curTemp >= consumerConfig.getTemperatureLowLimit();
    }
    
}
