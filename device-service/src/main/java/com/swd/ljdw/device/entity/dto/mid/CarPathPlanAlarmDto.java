package com.swd.ljdw.device.entity.dto.mid;

import lombok.Data;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 17:15
 */
@Data
public class CarPathPlanAlarmDto {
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
    private String createTime;
    private String updateTime;

    private List<CarBusinessPathPlanDto> cars;
    private String name;
    private String startAddress;
    private String endAddress;
}
