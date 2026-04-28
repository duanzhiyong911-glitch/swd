package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

/**
 * 实时信息上报消息 (0x02)
 * 
 * @author ch
 * @since 2025/9/10
 */
@Data
public class RealTimeInfoMsg{

    // 数据采集时间 6字节
    private String dataCollectionTime;

    // 整车数据
    private VehicleData vehicleData;

    // 驱动电机数据
    private MotorData motorData;

    // 燃料电池数据
    private FuelCellData fuelCellData;

    // 发动机数据
    private EngineData engineData;

    // 车辆位置数据
    private LocationData locationData;

    // 极值数据
    private ExtremeData extremeData;

    // 报警数据
    private AlarmData alarmData;
}
