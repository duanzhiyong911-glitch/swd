package com.swd.ljdw.device.entity.pojo.delayAlarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * 延迟告警信息实体类
 * 封装了延迟告警的基本信息和时间计算逻辑
 * 
 * @author xJh
 * @date 2025/7/1
 */
@Data
@AllArgsConstructor
@Builder
public class DelayAlarmInfo {
    
    /** 设备IMEI号 */
    private String imei;

    /** 设备ID */
    private Long carId;

    /** 告警类型ID */
    private Integer alarmId;

    /** 告警开关类型ID */
    private Integer switchTypeId;

    /** 设备型号 */
    private Integer machineType;

    /** 延迟推送分钟数 */
    private Integer delayMinutes;

    /** 
     * 告警触发时间
     * 时区：UTC+8
     * 格式：yyyy-MM-dd HH:mm:ss
     */
    private String triggerTime;

    /**
     * 实际告警推送时间
     * 延迟告警：触发时间 + 延迟分钟数
     * 非延迟告警：等于触发时间
     * 时区：UTC+0
     * 格式：yyyy-MM-dd HH:mm:ss
     */
    private String alarmTime;

    /**
     * 推送时的设备状态
     * 注意：使用runStatus有个问题，静止和离线都是1，所以需要区分处理
     */
    private Integer pushStatus;

    /** 是否已经推送过 */
    private Boolean isPushed;
    
    /** 延迟告警车辆配置ID */
    private Long delayAlarmCarConfigId;

    /**
     * 计算并设置告警时间
     * 根据延迟分钟数计算实际的告警推送时间
     * 
     * <p>计算逻辑：
     * <ul>
     * <li>延迟告警（delayMinutes > 0）：alarmTime = triggerTime + delayMinutes</li>
     * <li>非延迟告警（delayMinutes <= 0）：alarmTime = triggerTime</li>
     * <li>异常情况：alarmTime = triggerTime</li>
     * </ul>
     * 
     * <p>时区转换：
     * <ul>
     * <li>输入triggerTime：UTC+8</li>
     * <li>输出alarmTime：UTC+0</li>
     * </ul>
     */
    public void calculateAlarmTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            // 解析触发时间
            Date triggerDate = sdf.parse(this.triggerTime);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(triggerDate);
            
            // 如果是延迟告警，添加延迟分钟数
            if (this.delayMinutes != null && this.delayMinutes > 0) {
                calendar.add(Calendar.MINUTE, this.delayMinutes);
            }
            
            // 转换为UTC时间并格式化
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            this.alarmTime = sdf.format(calendar.getTime());
            
        } catch (Exception e) {
            // 异常情况下，告警时间等于触发时间
            this.alarmTime = this.triggerTime;
        }
    }
}
