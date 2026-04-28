package com.swd.ljdw.general.entity.pojo;

import lombok.Data;

@Data
public class CarFenceAlarm {
    private Long userId;
    private Long carFenceId;
    private Long fkId;
    private Integer fkIdType;
    private Integer alarmType;
    private String imei;
    /**
     * 入围栏时间
     * */
    private String inTime;
    /**
     * 出围栏时间
     * */
    private String outTime;
    private String alarmTime;
    /**
     * 停留时长（s）
     * */
    private Integer durationTime;
    private String pointDt;
    private Double lon;
    private Double lat;
}
