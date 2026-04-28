package com.swd.ljdw.alarm.entity.dto.mid;

import lombok.Data;

@Data
public class PathPlanAlarmSwitchRedisDto {
    private Long id;
    /** 线路id */
    private Long pathPlanId;
    /** 开始触发时间 */
    private String triggerStartTime;
    /** 结束触发时间 */
    private String triggerEndTime;
    /** 偏移距离 */
    private Double offsetDistance;
    /** 总开关 */
    private Integer mainSwitch;
    /** 超速告警开关 */
    private Integer overSpeedOpen;
    /** 超速告警阈值 */
    private Double overSpeedThreshold;
    /** 告警时间间隔 */
    private Integer alarmTimeInterval;
    private Long userId;
    private String points;
}
