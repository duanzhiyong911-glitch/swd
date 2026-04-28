package com.swd.ljdw.api.pojo.location.api;

import lombok.Data;

/**
 * @author lrk
 * @date 2025/8/29
 */
@Data
public class CarBluetoothDTO {

    private Long id;

    /**
     * 设备ID
     */
    private Long carId;

    /**
     * imei
     */
    private String imei;

    /**
     * 蓝牙模块应用业务类型，1：载重1，2：油箱1，3：油箱2
     */
    private Integer bizType;

    /**
     * 蓝牙模块MAC地址
     */
    private String mac;

    /**
     * 是否启用
     */
    private Boolean enable;

    private String name;

    private String pairSerNO;

}
