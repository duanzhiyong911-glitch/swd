package com.swd.ljdw.general.entity.pojo;

import lombok.Data;

@Data
public class CarInOutFenceAlarm {
    private Long id;
    private Long userId;
    private Long carFenceId;
    private String imei;
    private String inTime;
    private String outTime;
    private Integer duration;
}
