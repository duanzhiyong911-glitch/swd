package com.swd.ljdw.protocol.protoGB32960.entity;

import lombok.Data;

/**
 * 车辆位置数据
 * 
 * @author ch
 * @since 2025/9/10
 */
@Data
public class LocationData {

    // 定位状态 1字节
    // 0,有效定位;1;无效定位
    private int locationStatus;

    // 经度 4字节 (1/1000000度)
    private double longitude;

    // 纬度 4字节 (1/1000000度)
    private double latitude;
}
