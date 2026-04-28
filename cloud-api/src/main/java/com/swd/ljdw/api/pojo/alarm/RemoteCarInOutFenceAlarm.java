package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class RemoteCarInOutFenceAlarm {
    private Long id;
    private Long userId;
    private Long carFenceId;
    private String imei;
    private String inTime;
    private String outTime;
    private Integer duration;
}
