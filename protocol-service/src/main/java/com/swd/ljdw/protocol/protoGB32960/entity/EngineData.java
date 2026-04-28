package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

/**
 * 发动机数据
 * 
 * @author ch
 * @since 2025/9/10
 */
@Data
public class EngineData {

    // 发动机状态 1字节
    private int engineStatus;

    // 曲轴转速 2字节 (1r/min)
    private int crankshaftSpeed;

    // 燃料消耗率 2字节 (0.01L/100km)
    private double fuelConsumptionRate;
}
