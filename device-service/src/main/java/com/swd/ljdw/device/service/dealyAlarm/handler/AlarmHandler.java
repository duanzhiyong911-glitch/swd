package com.swd.ljdw.device.service.dealyAlarm.handler;

import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;

/**
 * 告警处理器接口
 * 使用于需要延迟告警的类型
 * 
 * @author xJh
 * @date 2025/7/3
 */
public interface AlarmHandler {
    
    /**
     * 判断是否支持指定的告警类型
     * 
     * @param alarmId 告警类型ID
     * @return true-支持，false-不支持
     */
    boolean support(Integer alarmId);
    
    /**
     * 判断是否应该触发告警
     * 
     * @param config 车辆告警配置
     * @param status 车辆监控状态
     * @return true-应该触发，false-不应该触发
     */
    boolean shouldTriggerAlarm(DelayAlarmCarConfig config, MonitorStatusVo status);
    
    /**
     * 重新计算延迟告警时间
     * 
     * @param alarmInfo 原始告警信息
     * @param status 当前车辆状态
     * @param config 车辆配置
     * @return 新的延迟告警信息，如果应该立即触发则返回null
     */
    DelayAlarmInfo recalculateDelayAlarm(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config);

    /**
     * 处理队列中不满足告警条件的情况
     * 
     * @param alarmInfo 告警信息
     * @param status 车辆状态
     * @param config 车辆配置
     * @return 更新后的配置
     */
    DelayAlarmCarConfig handlerUnQueue(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config);

    /**
     * 处理队列中满足告警条件的情况
     * 
     * @param alarmInfo 告警信息
     * @param status 车辆状态
     * @param config 车辆配置
     * @return 更新后的配置
     */
    DelayAlarmCarConfig handlerCompleteQueue(DelayAlarmInfo alarmInfo, MonitorStatusVo status, DelayAlarmCarConfig config);

    /**
     * 判断是否需要发送告警
     * 
     * @param config 车辆配置
     * @param status 车辆状态
     * @return 1-需要推送且更新，2-无需推送
     */
    Boolean shouldSendAlarm(DelayAlarmCarConfig config, MonitorStatusVo status);

    /**
     * 判断推送过的设备状态是否发生变更
     * 
     * @param status 当前车辆状态
     * @param config 车辆配置
     * @return true-状态已变更，false-状态未变更
     */
    boolean isStatusChanged(MonitorStatusVo status, DelayAlarmCarConfig config);
}