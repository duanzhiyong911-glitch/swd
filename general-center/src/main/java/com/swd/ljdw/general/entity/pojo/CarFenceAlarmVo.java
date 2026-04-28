package com.swd.ljdw.general.entity.pojo;

import lombok.Data;

import java.math.BigDecimal;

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
    /**
     * 围栏超速 速度
     */
    private BigDecimal speed;

    /**
     * 围栏超速 限速
     */
    private BigDecimal speedLimit;
}
