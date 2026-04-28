package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @author lrk
 * @date 2025/11/24
 */
@Data
@TableName("t_car_bluetooth_pair_log")
public class CarBluetoothPairLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备号
     */
    @TableField(value = "imei")
    private String imei;

    /**
     * 设备ID
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 蓝牙模块应用业务类型，1：载重1，2：油箱1，3：油箱2
     */
    @TableField(value = "biz_type")
    private Integer bizType;

    /**
     * 蓝牙模块MAC地址
     */
    @TableField(value = "mac")
    private String mac;

    /**
     * 操作类型，1：配对，2：解除配对
     */
    @TableField(value = "handle_type")
    private Integer handleType;

    public static CarBluetoothPairLog buildPairLog(Long carId, String imei, Integer bizType, String mac) {
        CarBluetoothPairLog carBluetoothPairLog = new CarBluetoothPairLog();
        carBluetoothPairLog.setCarId(carId);
        carBluetoothPairLog.setImei(imei);
        carBluetoothPairLog.setBizType(bizType);
        carBluetoothPairLog.setMac(mac);
        carBluetoothPairLog.setHandleType(1);
        return carBluetoothPairLog;
    }

    public static CarBluetoothPairLog buildUnPairLog(Long carId, String imei, Integer bizType, String mac) {
        CarBluetoothPairLog carBluetoothPairLog = new CarBluetoothPairLog();
        carBluetoothPairLog.setCarId(carId);
        carBluetoothPairLog.setImei(imei);
        carBluetoothPairLog.setBizType(bizType);
        carBluetoothPairLog.setMac(mac);
        carBluetoothPairLog.setHandleType(2);
        return carBluetoothPairLog;
    }

}
