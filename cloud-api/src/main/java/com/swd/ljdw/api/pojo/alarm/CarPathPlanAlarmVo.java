package com.swd.ljdw.api.pojo.alarm;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.List;

@Data
public class CarPathPlanAlarmVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /** 线路id */
    @JsonSerialize(using = ToStringSerializer.class)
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

    private List<CarBusinessPathPlanVo> cars;
    private String name;
    private String startAddress;
    private String endAddress;
}
