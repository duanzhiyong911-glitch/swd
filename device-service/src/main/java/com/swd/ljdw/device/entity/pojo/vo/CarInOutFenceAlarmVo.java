package com.swd.ljdw.device.entity.pojo.vo;

import lombok.Data;

@Data
public class CarInOutFenceAlarmVo {
    private Integer xh;
    private Long carId;
    private String imei;
    private String machineName;
    private String userName;
    private String fenceName;
    private Integer fenceType;
    private String inTime;
    private String outTime;
    private Integer duration;
}
