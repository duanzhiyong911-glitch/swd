package com.swd.ljdw.device.service.dealyAlarm.handler;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 离线告警处理器
 * 负责处理车辆离线告警的逻辑
 * 
 * @author xJh
 * @date 2025/7/3
 */
@Slf4j
@Component
public class OfflineAlarmHandler implements AlarmHandler {
    
    /** 无线设备离线延迟时间（分钟） */
    private static final int WIRELESS_OFFLINE_DELAY_MINUTES = 30;
    
    /** 有线设备离线延迟时间（分钟） */
    private static final int WIRED_OFFLINE_DELAY_MINUTES = 10;
    
    /** 毫秒转分钟 */
    private static final long MILLISECONDS_TO_MINUTES = 1000 * 60;
    
    /** 分钟转毫秒 */
    private static final long MINUTES_TO_MILLISECONDS = 1000 * 60;
    
    /** 在线状态值 */
    private static final int ONLINE_STATUS = 1;
    
    /** 离线状态值 */
    private static final int OFFLINE_STATUS = -1;

    /** 离线状态值 */
    private static final int COMMON_ALARM_TYPE = -1;

    /** 时间格式化器 */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private RedisService redisService;
    
    @Override
    public boolean support(Integer alarmId) {
        return alarmId != null && alarmId.equals(AlarmTypeConstant.ALARM_TYPE_OFFLINE);
    }
    
    @Override
    public boolean shouldTriggerAlarm(DelayAlarmCarConfig config, MonitorStatusVo status) {
        // 没有统计时间，说明都没定位，直接过滤
//        if (status.getStaticTime() == null) {
//            log.debug("设备{}没有统计时间，跳过离线告警检查", config.getImei());
//            return false;
//        }

        // 如果在线，直接返回
        if (status.getOnline() == ONLINE_STATUS) {
            log.debug("设备{}当前在线，跳过离线告警检查", config.getImei());
            return false;
        }

        // 计算离线时间（分钟）
        long offlineMinutes = calculateOfflineMinutes(status);
        
        // 判断是否超过阈值
        boolean shouldTrigger = offlineMinutes >= config.getValue();
        //如果阈值过小，也可能是设备在极短时间内发生了状态变更，导致定时任务错过。
        //如果严格，这里可以如果离线时间<1分钟，去更新库表状态，让ispushed=0
        if (shouldTrigger) {
            log.debug("设备{}离线时间{}分钟，超过阈值{}分钟，触发告警", 
                    config.getImei(), offlineMinutes, config.getValue());
        }
        
        return shouldTrigger;
    }

    @Override
    public DelayAlarmInfo recalculateDelayAlarm(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config) {
        try {
            if (status.getStaticTime() == null) {
                log.warn("车辆{}状态时间为空，无法重新计算延迟时间", alarmInfo.getCarId());
                return null;
            }
            
            // 计算已经离线的时间（分钟）
            long offlineMinutes = calculateOfflineMinutes(status);
            
            if (offlineMinutes >= config.getValue()) {
                // 已经超过阈值，应该立即触发
                log.debug("设备{}离线时间{}分钟已超过阈值{}分钟，立即触发告警", 
                        config.getImei(), offlineMinutes, config.getValue());
                return null;
            }
            
            // 计算还需要延迟的时间
            long remainingMinutes = config.getValue() - offlineMinutes;
            
            // 获取离线开始时间
            long offlineStartTime = getOfflineStartTime(status);
            
            // 创建新的告警信息
            DelayAlarmInfo newAlarmInfo = DelayAlarmInfo.builder()
                    .carId(alarmInfo.getCarId())
                    .imei(alarmInfo.getImei())
                    .alarmId(alarmInfo.getAlarmId())
                    .machineType(status.getMachineType())
                    .delayMinutes((int) remainingMinutes)
                    .triggerTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(offlineStartTime)))
                    .pushStatus(status.getRunStatus())
                    .isPushed(false)
                    .delayAlarmCarConfigId(config.getId())
                    .build();
            
            newAlarmInfo.calculateAlarmTime();
            
            log.debug("重新计算离线告警延迟时间：设备{}还需延迟{}分钟", 
                    config.getImei(), remainingMinutes);
            
            return newAlarmInfo;
            
        } catch (Exception e) {
            log.error("重新计算离线告警延迟时间异常：{}", alarmInfo, e);
            return null;
        }
    }

    @Override
    public DelayAlarmCarConfig handlerUnQueue(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config) {
        log.debug("处理不满足条件的离线告警：设备{}", config.getImei());
        config.setPushStatus(OFFLINE_STATUS);
        config.setPushDelayStatus(OFFLINE_STATUS);
        config.setIsPushed(false);
        config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return config;
    }

    @Override
    public DelayAlarmCarConfig handlerCompleteQueue(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config) {
        log.debug("处理满足条件的离线告警：设备{}", config.getImei());
        config.setIsPushed(true);
        config.setPushStatus(status.getOnline());
        config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return config;
    }

    @Override
    public Boolean shouldSendAlarm(DelayAlarmCarConfig config, MonitorStatusVo status) {
        if (!config.getIsPushed()) {
            log.debug("设备{}首次满足离线告警条件，需要推送", config.getImei());
            config.setIsPushed(true);
            config.setPushStatus(status.getOnline());
            config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
            return true; // 需要推送且更新
        }
        return false; // 无需推送
    }

    @Override
    public boolean isStatusChanged(MonitorStatusVo status, DelayAlarmCarConfig config) {
        if (config.getIsPushed()) {
            // 状态变更，更新配置
            if (!Objects.equals(config.getPushStatus(), status.getOnline())) {
                log.info("车辆{}离线状态变更（{}->{}），更新告警处理状态", 
                        config.getCarId(), config.getPushStatus(), status.getOnline());
                // 重置推送状态
                config.setIsPushed(false);
                config.setPushStatus(OFFLINE_STATUS);
                config.setPushDelayStatus(COMMON_ALARM_TYPE);
                config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
                return true;
            } else {
                log.debug("车辆{}离线状态未变更，无需更新告警处理状态", config.getCarId());
                return false;
            }
        }
        return false;
    }
    
    /**
     * 计算设备离线时间（分钟）
     * 
     * @param status 车辆状态
     * @return 离线时间（分钟）
     */
    private long calculateOfflineMinutes(MonitorStatusVo status) {
        long currentTime = System.currentTimeMillis();
        long offlineStartTime = getOfflineStartTime(status);
        return (currentTime - offlineStartTime) / MILLISECONDS_TO_MINUTES;
    }
    
    /**
     * 获取离线开始时间
     * 平台在现实状态上，无线设备会延迟30分钟，有线设备会延迟10分钟更新离线状态
     * 但是实际上的离线时间还是以设备最终上传的信号时间为准
     * 
     * @param status 车辆状态
     * @return 离线开始时间戳
     */
    private long getOfflineStartTime(MonitorStatusVo status) {
        long baseTime = status.getHeartTime();
        Boolean isWireless = status.getWireless();
        // 查看是否有离线判断配置
        int offLineSwitchValue = getOffLineSwitchValue(status.getImei());
        if (offLineSwitchValue > 0) {
           return baseTime + offLineSwitchValue * MINUTES_TO_MILLISECONDS;
        }
        //没有离线判断配置
        if (Boolean.TRUE.equals(isWireless)) {
            // 无线设备，加30分钟
            return baseTime + WIRELESS_OFFLINE_DELAY_MINUTES * MINUTES_TO_MILLISECONDS;
        } else {
            // 有线设备，加10分钟
            return baseTime + WIRED_OFFLINE_DELAY_MINUTES * MINUTES_TO_MILLISECONDS;
        }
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