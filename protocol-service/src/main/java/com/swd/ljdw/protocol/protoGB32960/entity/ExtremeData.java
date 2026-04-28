package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

/**
 * 极值数据
 * 
 * @author ch
 * @since 2025/9/10
 */
@Data
public class ExtremeData {

    // 最高电压电池子系统号 1字节
    private int maxVoltageBatterySubsystemNumber;

    // 最高电压电池单体代号 1字节
    private int maxVoltageBatteryCode;

    // 电池单体电压最高值 2字节 (0.001V)
    private double maxBatteryVoltage;

    // 最低电压电池子系统号 1字节
    private int minVoltageBatterySubsystemNumber;

    // 最低电压电池单体代号 1字节
    private int minVoltageBatteryCode;

    // 电池单体电压最低值 2字节 (0.001V)
    private double minBatteryVoltage;

    // 最高温度子系统号 1字节
    private int maxTemperatureSubsystemNumber;

    // 最高温度探针代号 1字节
    private int maxTemperatureProbeCode;

    // 最高温度值 1字节 (偏移量40℃，单位1℃)
    private int maxTemperature;

    // 最低温度子系统号 1字节
    private int minTemperatureSubsystemNumber;

    // 最低温度探针代号 1字节
    private int minTemperatureProbeCode;

    // 最低温度值 1字节 (偏移量40℃，单位1℃)
    private int minTemperature;
}
