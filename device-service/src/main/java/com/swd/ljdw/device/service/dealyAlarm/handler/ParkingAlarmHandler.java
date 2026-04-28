package com.swd.ljdw.device.service.dealyAlarm.handler;

import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.PositionRunStatusConstant;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Objects;

/**
 * 停车告警处理器
 * 负责处理车辆停车超时告警的逻辑
 * 
 * @author xJh
 * @date 2025/7/3
 */
@Slf4j
@Component
public class ParkingAlarmHandler implements AlarmHandler {
    
    /** 停车状态：速度为0 */
    private static final int PARKING_SPEED = 0;
    
    /** 毫秒转分钟 */
    private static final long MILLISECONDS_TO_MINUTES = 1000 * 60;
    
    /** 怠速时间数据前缀 */
    private static final String IDLE_TIME_PREFIX = "idleTime=";
    
    /** 状态未变更时的返回值 */
    private static final int NO_PUSH_NEEDED = 2;
    
    /** 需要推送的返回值 */
    private static final int PUSH_NEEDED = 1;
    
    /** 推送状态重置值 */
    private static final int PUSH_STATUS_RESET = -1;

    /** 离线状态值 */
    private static final int COMMON_ALARM_TYPE = -1;
    
    /** 时间格式化器 */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public boolean support(Integer alarmId) {
        return alarmId != null && alarmId.equals(AlarmTypeConstant.ALARM_TYPE_PARKING_OVERTIME);
    }

    @Override
    public boolean shouldTriggerAlarm(DelayAlarmCarConfig config, MonitorStatusVo status) {
        // 检查基础数据完整性
        if (!isStatusDataComplete(status)) {
            log.debug("设备{}状态数据不完整，跳过停车告警检查", config.getImei());
            return false;
        }

        // 检查速度是否为0
        if (!isParkedStatus(status)) {
            log.debug("设备{}不在停车状态，跳过停车告警检查", config.getImei());
            return false;
        }
        //检查是否离线了，如果离线了，则不推送
        if (status.getOnline() == 0) {
            log.debug("设备{}当前离线，跳过停车告警检查", config.getImei());
            return false;
        }
        
        // 计算停车时间 ： 因为目前静止状态的时间和怠速都是独立统计的，所以只有在同一个状态持续多久时间才会生效
        long parkingMinutes = calculateParkingTime(status);
        if (parkingMinutes < 0) {
            log.debug("设备{}停车时间计算失败，跳过停车告警检查", config.getImei());
            return false;
        }
        
        boolean shouldTrigger = parkingMinutes >= config.getValue();
        
        if (shouldTrigger) {
            log.debug("设备{}停车时间{}分钟，超过阈值{}分钟，触发告警", 
                    config.getImei(), parkingMinutes, config.getValue());
        }
        
        return shouldTrigger;
    }
    
    @Override
    public DelayAlarmInfo recalculateDelayAlarm(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config) {
        try {
            if (!isStatusDataComplete(status)) {
                log.warn("车辆{}状态信息不完整，无法重新计算停车延迟时间", alarmInfo.getCarId());
                return null;
            }
            
            // 对于停车告警，基于停车开始时间计算
            long parkingMinutes = calculateParkingTime(status);
            if (parkingMinutes < 0) {
                log.warn("车辆{}停车时间计算失败，无法重新计算停车延迟时间", alarmInfo.getCarId());
                return null;
            }
            
            if (parkingMinutes >= config.getValue()) {
                // 已经超过阈值，应该立即触发
                log.debug("设备{}停车时间{}分钟已超过阈值{}分钟，立即触发告警", 
                        config.getImei(), parkingMinutes, config.getValue());
                return null;
            }
            
            // 计算还需要延迟的时间
            long remainingMinutes = config.getValue() - parkingMinutes;
            
            // 创建新的告警信息
            DelayAlarmInfo newAlarmInfo = DelayAlarmInfo.builder()
                    .carId(alarmInfo.getCarId())
                    .imei(alarmInfo.getImei())
                    .alarmId(alarmInfo.getAlarmId())
                    .machineType(status.getMachineType())
                    .delayMinutes((int) remainingMinutes)
                    .pushStatus(status.getRunStatus())
                    .isPushed(false)
                    .delayAlarmCarConfigId(config.getId())
                    .build();
            
            newAlarmInfo.calculateAlarmTime();
            
            log.debug("重新计算停车告警延迟时间：设备{}还需延迟{}分钟", 
                    config.getImei(), remainingMinutes);
            
            return newAlarmInfo;
            
        } catch (Exception e) {
            log.error("重新计算停车告警延迟时间异常：{}", alarmInfo, e);
            return null;
        }
    }

    @Override
    public DelayAlarmCarConfig handlerUnQueue(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config) {
        log.debug("处理不满足条件的停车告警：设备{}", config.getImei());
        config.setPushStatus(null);
        config.setPushDelayStatus(PUSH_STATUS_RESET);
        config.setIsPushed(false);
        config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return config;
    }

    @Override
    public DelayAlarmCarConfig handlerCompleteQueue(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config) {
        log.debug("处理满足条件的停车告警：设备{}", config.getImei());
        int pushStatus = buildPushStatus(status);
        config.setIsPushed(true);
        config.setPushStatus(pushStatus);
        config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        return config;
    }

    @Override
    public Boolean shouldSendAlarm(DelayAlarmCarConfig config, MonitorStatusVo status) {
        if (!config.getIsPushed()) {
            log.debug("设备{}首次满足停车告警条件，需要推送", config.getImei());
            int pushStatus = buildPushStatus(status);
            config.setIsPushed(true);
            config.setPushStatus(pushStatus);
            config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
            return true;
        }
        return false;
    }

    @Override
    public boolean isStatusChanged(MonitorStatusVo status, DelayAlarmCarConfig config) {
        if (config.getIsPushed()) {
            int currentPushStatus = buildPushStatus(status);
            if (!Objects.equals(config.getPushStatus(), currentPushStatus)) {
                log.info("车辆{}停车状态变更（{}->{}），更新告警处理状态", 
                        config.getCarId(), config.getPushStatus(), currentPushStatus);
                // 重置推送状态
                config.setIsPushed(false);
                config.setPushStatus(PUSH_STATUS_RESET);
                config.setPushDelayStatus(COMMON_ALARM_TYPE);
                config.setUpdateTime(LocalDateTime.now().format(DATE_TIME_FORMATTER));
                return true;
            } else {
                log.debug("车辆{}停车状态未变更，无需更新告警处理状态", config.getCarId());
                return false;
            }
        }
        return false;
    }
    
    /**
     * 检查状态数据是否完整
     * 
     * @param status 车辆状态
     * @return true-数据完整，false-数据不完整
     */
    private boolean isStatusDataComplete(MonitorStatusVo status) {
        return status.getSpeed() != null && status.getStaticTime() != null;
    }
    
    /**
     * 判断是否处于停车状态
     * 
     * @param status 车辆状态
     * @return true-停车状态，false-非停车状态
     */
    private boolean isParkedStatus(MonitorStatusVo status) {
        return status.getSpeed() == PARKING_SPEED;
    }
    
    /**
     * 计算停车时间（分钟）
     * 
     * @param status 车辆状态
     * @return 停车时间（分钟），失败返回-1
     */
    private long calculateParkingTime(MonitorStatusVo status) {
        long currentTime = System.currentTimeMillis();
        long parkingStartTime = 0;
        
        if (PositionRunStatusConstant.IDLE.equals(status.getRunStatus())) {
            // 处于怠速状态
            parkingStartTime = getIdleStartTime(status);
        } else if (PositionRunStatusConstant.STATIC.equals(status.getRunStatus())) {
            // 处于静止状态
            parkingStartTime = status.getStaticTime();
        } else {
            // 其他状态不认为是停车
            return -1;
        }
        
        if (parkingStartTime <= 0) {
            return -1;
        }
        
        return (currentTime - parkingStartTime) / MILLISECONDS_TO_MINUTES;
    }
    
    /**
     * 获取怠速开始时间
     * 
     * @param status 车辆状态
     * @return 怠速开始时间戳，失败返回-1
     */
    private long getIdleStartTime(MonitorStatusVo status) {
        String exData = status.getExData();
        if (exData == null || exData.isEmpty()) {
            return -1;
        }
        
        return Arrays.stream(exData.split(";"))
                .map(String::trim)
                .filter(pair -> pair.startsWith(IDLE_TIME_PREFIX))
                .findFirst()
                .map(pair -> {
                    try {
                        return Long.parseLong(pair.split("=")[1]);
                    } catch (Exception e) {
                        log.warn("解析怠速时间失败：{}", pair, e);
                        return -1L;
                    }
                })
                .orElse(-1L);
    }
    
    /**
     * 构建推送状态
     * 组合运行状态和在线状态
     * 
     * @param status 车辆状态
     * @return 推送状态
     */
    private int buildPushStatus(MonitorStatusVo status) {
        return Integer.parseInt(status.getRunStatus() + "" + status.getOnline());
    }
} 