package com.swd.ljdw.device.entity.pojo.vo;

import lombok.Data;

@Data
public class CarRouteAlarmVo {

    /** 设备名称 */
    private String machineName;

    /** 设备所属用户 */
    private String userName;

    /** 线路名称 */
    private String pathPlanName;

    private Integer alarmType;

    private Integer speed;

    private String pointTime;

    private Double lon;
    private Double lat;
    private Double lonc;
    private Double latc;
}
