package com.swd.ljdw.function.pack.entity.pojo.serviceProvider;

import lombok.Data;

@Data
public class ServiceProviderCarInfo {
    /**
     * 车辆id
     */
    private Long carId;
    /**
     * imei
     */
    private String imei;
    /**
     * 设备类型
     */
    private String machineType;
    /**
     * 服务商id
     */
    private Long id;
    /**
     * B端用户id
     */
    private Long bisUserId;
    /**
     * 用户名
     */
    private String name;

    private String parentLink;

    private String userName;

    private String machineTypeName;

}
