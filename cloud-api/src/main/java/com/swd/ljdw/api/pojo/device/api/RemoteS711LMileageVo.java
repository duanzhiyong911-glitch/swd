package com.swd.ljdw.api.pojo.device.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description S711L对外api返参
 * @Author ZCone
 * @Since 2022/9/19 15:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteS711LMileageVo {

    /**
     * 车辆id
     */
    private Long carId;

    /**
     * imei
     */
    private String imei;

    /**
     * 车架号
     */
    private String vin;

    /**
     * 激活时间
     */
    private String activeTime;

    /**
     * 仪表里程
     */
    private String meterMileage;

    /**
     * 速度里程
     */
    private String speedMileage;

    /**
     * 断电/拆机报警数量
     */
    private Integer alarmCount;

}
