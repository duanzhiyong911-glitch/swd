package com.swd.ljdw.alarm.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class CarInOutFenceAlarmVo {
    private Integer xh;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    private String imei;
    private String machineName;
    private String userName;
    private String fenceName;
    private Integer fenceType;
    private String inTime;
    private String outTime;
    private Integer duration;
    // 所属客户名称
    private String customName;
}
