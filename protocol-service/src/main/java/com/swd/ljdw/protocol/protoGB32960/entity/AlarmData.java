package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

/**
 * 报警数据
 *
 * @author ch
 * @since 2025/9/10
 */
@Data
public class AlarmData {

    // 最高报警等级 1字节
    private int maxAlarmLevel;

    // 通用报警标志 4字节
    private long generalAlarmFlag;

    // 可充电储能装置故障总数 1字节
    private int energyStorageFaultCount;

    // 可充电储能装置故障代码列表 N字节
    private String energyStorageFaultCodes;

    // 驱动电机故障总数 1字节
    private int motorFaultCount;

    // 驱动电机故障代码列表 N字节
    private String motorFaultCodes;

    // 发动机故障总数 1字节
    private int engineFaultCount;

    // 发动机故障代码列表 N字节
    private String engineFaultCodes;

    // 其他故障总数 1字节
    private int otherFaultCount;

    // 其他故障代码列表 N字节
    private String otherFaultCodes;

}
