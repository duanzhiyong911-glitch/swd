package com.swd.ljdw.alarm.entity.dto.res;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CarFenceAlarmVo {
    private Integer xh;
    private String machineName;
    private String imei;
    private Long carId;
    private String userName;
    private String fenceName;
    private Integer alarmType;
    private String pointDt;
    private Double lat;
    private Double lon;
    private Double latC;
    private Double lonC;

    private String customName;


    /**
     * 限速
     */
    private BigDecimal speedLimit;

    /**
     * 速度
     */
    private BigDecimal speed;


    private Long fkId;

    private Integer fkIdType;
}
