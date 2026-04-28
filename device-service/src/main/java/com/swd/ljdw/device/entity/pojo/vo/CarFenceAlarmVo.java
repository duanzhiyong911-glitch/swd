package com.swd.ljdw.device.entity.pojo.vo;

import lombok.Data;

@Data
public class CarFenceAlarmVo {
    private Integer xh;
    private String machineName;
    private String userName;
    private String fenceName;
    private Integer alarmType;
    private String pointDt;
    private Double lat;
    private Double lon;
    private Double latC;
    private Double lonC;
}
