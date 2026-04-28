package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemoteCarFenceAlarm {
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
