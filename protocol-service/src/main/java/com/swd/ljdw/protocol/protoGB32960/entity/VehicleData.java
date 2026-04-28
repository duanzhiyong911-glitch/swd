package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

/**
 * 整车数据
 *
 * @author ch
 * @since 2025/9/10
 */
@Data
public class VehicleData {

    // 车辆状态 1字节
    // 车辆启动状态;0x01:车辆启动状态;0x02:熄火;0x03:其他状态;“0xFE”表 BYTE 车辆状态 示异常,“OxFF"表示无效
    private int vehicleStatus;

    // 充电状态 1字节
    private int chargeStatus;

    // 运行模式 1字节
    private int runningMode;

    // 车速 2字节 (0.1km/h)
    private double speed;

    // 累计里程 4字节 (0.1km)
    private double totalMileage;

    // 总电压 2字节 (0.1V)
    private double totalVoltage;

    // 总电流 2字节 (0.1A)
    private double totalCurrent;

    // SOC 1字节 (1%)
    private int soc;

    // DC-DC状态 1字节
    private int dcDcStatus;

    // 档位 1字节
    private int gear;

    // 绝缘电阻 2字节 (1kΩ)
    private int insulationResistance;

}
