package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

import java.util.List;

/**
 * 驱动电机数据
 *
 * @author ch
 * @since 2025/9/10
 */
@Data
public class MotorData {

    // 驱动电机个数 1字节
    private int motorCount;

    // 驱动电机数据列表
    private List<MotorInfo> motorInfoList;

    /**
     * 驱动电机信息
     */
    @Data
    public static class MotorInfo {

        // 驱动电机序号 1字节
        private int motorSequence;

        // 驱动电机状态 1字节
        private int motorStatus;

        // 驱动电机控制器温度 1字节 (偏移量40℃，单位1℃)
        private int controllerTemperature;

        // 驱动电机转速 2字节 (1r/min)
        private int motorSpeed;

        // 驱动电机转矩 2字节 (偏移量2000，单位0.1N·m)
        private double motorTorque;

        // 驱动电机温度 1字节 (偏移量40℃，单位1℃)
        private int motorTemperature;

        // 电机控制器输入电压 2字节 (0.1V)
        private double controllerInputVoltage;

        // 电机控制器直流母线电流 2字节 (0.1A)
        private double controllerDcCurrent;
    }
}
