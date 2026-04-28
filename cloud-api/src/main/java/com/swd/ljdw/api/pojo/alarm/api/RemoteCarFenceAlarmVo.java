package com.swd.ljdw.api.pojo.alarm.api;

import lombok.Data;

/**
 * @author LSY
 * @since 2025/2/17
 */
@Data
public class RemoteCarFenceAlarmVo {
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
    private Integer speed;
}
