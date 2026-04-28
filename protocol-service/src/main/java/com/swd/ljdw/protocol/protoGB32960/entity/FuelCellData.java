package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

/**
 * 燃料电池数据
 * 
 * @author ch
 * @since 2025/9/10
 */
@Data
public class FuelCellData {

    // 燃料电池电压 2字节 (0.1V)
    private double fuelCellVoltage;

    // 燃料电池电流 2字节 (0.1A)
    private double fuelCellCurrent;

    // 燃料消耗率 2字节 (0.01L/100km)
    private double fuelConsumptionRate;

    // 燃料电池温度探针总数 1字节
    private int temperatureProbeCount;

    // 探针温度值 1字节 (偏移量40℃，单位1℃)
    private int probeTemperature;

    // 氢系统中最高温度 1字节 (偏移量40℃，单位1℃)
    private int maxHydrogenSystemTemperature;

    // 氢系统中最高温度探针代号 1字节
    private int maxTemperatureProbeCode;

    // 氢气最高浓度 2字节 (1ppm)
    private int maxHydrogenConcentration;

    // 氢气最高浓度传感器代号 1字节
    private int maxConcentrationSensorCode;

    // 氢气最高压力 2字节 (0.1MPa)
    private double maxHydrogenPressure;

    // 氢气最高压力传感器代号 1字节
    private int maxPressureSensorCode;

    // 高压DC-DC状态 1字节
    private int highVoltageDcDcStatus;
}
